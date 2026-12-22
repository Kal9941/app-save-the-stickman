#!/usr/bin/env bash
# Publishes the test APK (devDebug; devRelease with --release) for one or more T-NNN requests into the Appium suite's docs/apk/ ([R-APK]).
# The APK is immutable (T-NNN_YYYYMMDD-HHmm.apk) and traced in docs/apk/MANIFEST.md there. Never calls adb.
# --release: the build reduced by R8, signed with the debug key so it installs over devDebug. The suite takes the
# newest APK by default: publish a devDebug one right after it.
# Usage: scripts/publish-apk.sh [--allow-dirty] [--release] T-NNN [T-MMM ...]
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
suite="${SUITE_DIR:-$root/../appium-save-the-stickman}"
queue="$suite/.agents/ROADMAP.md"
dest="$suite/docs/apk"
manifest="$dest/MANIFEST.md"
fail() { echo "publish-apk: $*" >&2; exit 1; }

allow_dirty=0
release=0
ids=()
for a in "$@"; do
  case "$a" in
    --allow-dirty) allow_dirty=1 ;;
    --release) release=1 ;;
    T-[0-9][0-9][0-9]) ids+=("$a") ;;
    *) fail "invalid argument '$a' (usage: scripts/publish-apk.sh [--allow-dirty] [--release] T-NNN [T-MMM ...])" ;;
  esac
done
[ "${#ids[@]}" -gt 0 ] || fail "usage: scripts/publish-apk.sh [--allow-dirty] [--release] T-NNN [T-MMM ...]"
[ -f "$queue" ] || fail "suite queue not found: $queue"

mapfile -t ids < <(printf '%s\n' "${ids[@]}" | sort -u)
for id in "${ids[@]}"; do
  grep -q -- "^- \*\*ID:\*\* \`$id\`" "$queue" || fail "$id not found in appium-save-the-stickman ROADMAP §6 (open it first)"
done

cd "$root"
commit="$(git rev-parse --short HEAD)"
if [ -n "$(git status --porcelain)" ]; then
  [ "$allow_dirty" -eq 1 ] || fail "working tree dirty (commit first or use --allow-dirty)"
  commit="$commit+dirty"
fi

# Label: one id, a+b for two, first..last for 3+ consecutive, joined with + otherwise.
nums=(); for id in "${ids[@]}"; do nums+=($((10#${id#T-}))); done
n=${#ids[@]}
if [ "$n" -ge 3 ] && [ $((nums[n-1] - nums[0])) -eq $((n - 1)) ]; then
  label="${ids[0]}..${ids[n-1]}"
else
  label="$(IFS=+; echo "${ids[*]}")"
fi
stamp="$(date '+%Y%m%d-%H%M')"
name="${label}_${stamp}.apk"
target="$dest/$name"
[ ! -e "$target" ] || fail "$name already exists (APKs are immutable; wait a minute or use another request)"

if [ "$release" -eq 1 ]; then
  flavor="devRelease"
  apk="$root/androidApp/build/outputs/apk/dev/release/androidApp-dev-release.apk"
  keystore="$HOME/.android/debug.keystore"
  [ -f "$keystore" ] || fail "debug keystore not found: $keystore"
  # Public credentials of the Android debug key; -P wins over the upload key of secrets.properties.
  ./gradlew.bat :androidApp:assembleDevRelease -x :androidApp:uploadCrashlyticsMappingFileDevRelease -q \
    "-Pforca.release.storeFile=$(cygpath -m "$keystore")" -Pforca.release.storePassword=android \
    -Pforca.release.keyAlias=androiddebugkey -Pforca.release.keyPassword=android >&2
else
  flavor="devDebug"
  apk="$root/androidApp/build/outputs/apk/dev/debug/androidApp-dev-debug.apk"
  ./gradlew.bat :androidApp:assembleDevDebug -q >&2
fi
[ -f "$apk" ] || fail "build output not found: $apk"

# Everything the manifest needs is computed before the APK gets its final name, so a failure
# never leaves an immutable APK without its manifest block.
sha="$(sha256sum "$apk" | cut -d' ' -f1)"
version="$(grep -m1 '^versionName=' version.properties | cut -d= -f2 | tr -d '\r')"
vcode="$(grep -m1 '^versionCode=' version.properties | cut -d= -f2 | tr -d '\r')"
previous=""
[ ! -f "$manifest" ] || previous="$(grep -oE '^- Commit: [0-9a-f]+' "$manifest" | tail -1 | sed 's/- Commit: //' || true)"
if [ -n "$previous" ] && git cat-file -e "$previous" 2>/dev/null; then
  changes="$(git log --oneline "$previous..HEAD" | sed 's/^/  - /')"
  [ -n "$changes" ] || changes="  - (no new commits)"
else
  changes="  - first APK"
fi

mkdir -p "$dest"
part="$target.part"
trap 'rm -f "$part"' EXIT
cp "$apk" "$part"
# Never overwrite: another run may have created the same name during the build.
[ ! -e "$target" ] || fail "$name appeared during the build (APKs are immutable)"
[ -f "$manifest" ] || printf '# Test APK manifest\n\n> Written by app-save-the-stickman scripts/publish-apk.sh; one block per APK, newest last.\n' > "$manifest"
{
  printf '\n## %s\n' "$name"
  printf -- '- Commit: %s · Built: %s · Flavor: %s · versionName %s · versionCode %s\n' "$commit" "$(date '+%Y-%m-%d %H:%M')" "$flavor" "$version" "$vcode"
  printf -- '- Requests: %s\n' "${ids[*]}"
  printf -- '- Changes since previous APK:\n%s\n' "$changes"
  printf -- '- SHA-256: %s\n' "$sha"
} >> "$manifest"
mv -n "$part" "$target"
[ -f "$target" ] && [ ! -e "$part" ] || fail "could not move $part to $name"
echo "$target"
