#!/usr/bin/env bash
# D-24: no online word may ship in the APK. Fails when a practice word is in the db's online word file.
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
pack="$root/androidApp/src/main/assets/practice/words.json"
online="${1:-$root/../db-save-the-stickman/supabase/words/r1-words.json}"
[ -f "$online" ] || { echo "online word file not found: $online" >&2; exit 2; }
node -e '
const fs = require("fs");
const fold = s => s.normalize("NFD").replace(/[̀-ͯ]/g, "").toUpperCase();
const pack = JSON.parse(fs.readFileSync(process.argv[1], "utf8")).words.map(w => w.word);
const online = new Set(JSON.parse(fs.readFileSync(process.argv[2], "utf8")).map(w => fold(w.word)));
const clash = pack.filter(w => online.has(fold(w)));
if (clash.length) { console.error("practice words in the online pool: " + clash.join(", ")); process.exit(1); }
console.log("practice pack disjoint: OK (" + pack.length + " words vs " + online.size + " online)");
' "$pack" "$online"
