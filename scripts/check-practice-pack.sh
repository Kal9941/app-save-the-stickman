#!/usr/bin/env bash
# D-24: no online word may ship in the APK. Fails when a practice word is in the db's online words of the same language.
# Usage: check-practice-pack.sh [db words folder]
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
packs="$root/androidApp/src/main/assets/practice"
words="${1:-$root/../db-save-the-stickman/supabase/words}"

check() { # pack, online word files of its language
  local pack="$1"; shift
  for f in "$@"; do [ -f "$f" ] || { echo "online word file not found: $f" >&2; exit 2; }; done
  node -e '
const fs = require("fs"), path = require("path");
const fold = s => s.normalize("NFD").replace(/[\u0300-\u036f]/g, "").toUpperCase();
const [file, ...online] = process.argv.slice(1);
const pack = JSON.parse(fs.readFileSync(file, "utf8")).words.map(w => w.word);
const pool = new Set(online.flatMap(f => JSON.parse(fs.readFileSync(f, "utf8")).map(w => fold(w.word))));
const clash = pack.filter(w => pool.has(fold(w)));
if (clash.length) { console.error(path.basename(file) + ": practice words in the online pool: " + clash.join(", ")); process.exit(1); }
console.log(path.basename(file) + " disjoint: OK (" + pack.length + " words vs " + pool.size + " online)");
' "$pack" "$@"
}

check "$packs/words.json" "$words/r1-words.json" "$words/batch2-words.json"
for lang in en es; do
  if [ -f "$packs/words-$lang.json" ]; then check "$packs/words-$lang.json" "$words/$lang-words.json"; else echo "words-$lang.json: not delivered yet"; fi
done
