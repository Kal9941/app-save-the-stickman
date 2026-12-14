#!/usr/bin/env bash
# Blocks a change to the APK without a version bump ([R-VERSION], AGENTS.md §0).
# Compares the working tree (staged, unstaged and untracked) with BASE (default HEAD): when any file that
# goes into the APK changed, version.properties must carry a higher versionName (4 parts) and versionCode.
# Usage: scripts/check-version.sh [BASE]
set -euo pipefail
cd "$(dirname "$0")/.."
base="${1:-HEAD}"
apk='^(androidApp/src/main/|androidApp/build\.gradle\.kts|androidApp/proguard-rules\.pro|shared/src/(commonMain|androidMain)/|shared/build\.gradle\.kts|gradle/libs\.versions\.toml|build\.gradle\.kts|settings\.gradle\.kts)'
changed="$({ git diff --name-only "$base"; git ls-files --others --exclude-standard; } | sort -u | grep -E "$apk" || true)"
if [ -z "$changed" ]; then echo "check-version: no APK change since $base"; exit 0; fi
field() { grep -m1 "^$1=" | cut -d= -f2 | tr -d '\r'; }
new_name="$(field versionName < version.properties)"
new_code="$(field versionCode < version.properties)"
if old="$(git show "$base:version.properties" 2>/dev/null)"; then
  old_name="$(field versionName <<<"$old")"; old_code="$(field versionCode <<<"$old")"
else # before version.properties existed the version lived in androidApp/build.gradle.kts
  gradle="$(git show "$base:androidApp/build.gradle.kts")"
  old_name="$(grep -m1 'versionName = "' <<<"$gradle" | sed -E 's/.*"(.*)".*/\1/')"
  old_code="$(grep -m1 'versionCode = [0-9]' <<<"$gradle" | sed -E 's/[^0-9]*([0-9]+).*/\1/')"
fi
higher="$(printf '%s\n%s\n' "$old_name" "$new_name" | sort -V | tail -1)"
if ! grep -qE '^[0-9]+\.[0-9]+\.[0-9]+\.[1-9][0-9]*$' <<<"$new_name"; then
  echo "check-version: versionName '$new_name' is not MAJOR.FEATURE.FIX.CHANGE (4 parts, last from 1)" >&2; exit 1
fi
if [ "$new_code" -le "$old_code" ] || [ "$new_name" = "$old_name" ] || [ "$higher" != "$new_name" ]; then
  echo "check-version: the APK changed but the version did not go up ($old_name ($old_code) -> $new_name ($new_code))" >&2
  echo "$changed" | sed 's/^/  changed: /' >&2
  echo "  bump version.properties: 4th +1 for any change, 3rd per bug fix, 2nd per feature/plan; versionCode +1; add a CHANGELOG.md entry" >&2
  exit 1
fi
grep -q "^## $new_name " CHANGELOG.md || { echo "check-version: CHANGELOG.md has no '## $new_name ' entry" >&2; exit 1; }
echo "check-version: OK $old_name ($old_code) -> $new_name ($new_code)"
