# R1 Plan 3 — Appium Contract Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Close R1 by handing the Appium suite a guarded selector contract, an APK publishing script and the first test request (`T-001`) for the guest scenarios.

**Architecture:** A JVM unit test in `androidApp` parses the live inventory (`.agents/PROJECT_CONTEXT.md` §10) and fails when a tag literal in the source is missing from it, so `[R-SELECTOR]` drift is caught by the gate instead of by the suite. `scripts/publish-apk.sh` builds `devDebug` and drops an immutable, traced APK into the suite's `docs/apk/`. `T-001` asks the suite to validate everything reachable as an anonymous guest with random words.

**Tech Stack:** Kotlin/JUnit 4 (`kotlin.test`) on the JVM, Bash (Git Bash on Windows), Gradle `assembleDevDebug`, `sha256sum`.

**Spec:** `docs/superpowers/specs/2026-12-11-r1-app-design.md` §10 (testability), §11 (testing), §12 step 6. Rules: `.agents/AGENTS.md` §8 `[R-SELECTOR]`, §10 `[R-APPIUMREQ]`/`[R-APK]`.

**Scope decisions (operator, 2026-12-13):**
- **D-33** No Play publication until the very last stage; everything runs on `dev`. `R1-08` (signed AAB, internal track) leaves R1 and moves into `R2-05` Play Store launch. No release signing, keystore or `prod` flavor work in this plan.
- `P-06` (dev-only email/password QA login) stays in `R2-01`. `T-001` covers only what a guest with random words can reach; win breakdown, level up and accented reveal wait for `P-06` (`Q-001` refused stands).

## Global Constraints

- Everything in plans 1 and 2 Global Constraints still holds (`[R-UISTD]`, pt-BR strings in `strings.xml`, English code/comments/docs, no secret printed or committed).
- Tag convention `<screen>_<type>_<name>`, screen prefixes: `home`, `points`, `offline`, `game`, `hint`, `result`, `levelup`, `notice`.
- APK name `T-NNN_YYYYMMDD-HHmm.apk` (ranges `T-001..T-003` for 3+ consecutive ids, `T-001+T-002` for two); destination `C:/Projetos/appium-jogo-forca/docs/apk/` (`*.apk` git-ignored there); trail in `docs/apk/MANIFEST.md` there; flavor `devDebug` only.
- An APK cites only `T-NNN` that already exist in `appium-jogo-forca/.agents/ROADMAP.md` §6. In the suite repo this session writes only its own `T-NNN` block and `docs/apk/` files, additive.
- Builds install only on the operator's phone (`adb -s FQ9TZPT86H8DZ5Z5` or `192.168.1.108:5555`), never on the suite's emulator.
- No commit inside the plan: the operator commits on request (`[R-PUSH]`).

**Test command (whole suite, last step of every code task):**
`./gradlew.bat :shared:allTests :androidApp:testDevDebugUnitTest :androidApp:assembleDevDebug :androidApp:lintDevDebug`
Expected: `BUILD SUCCESSFUL`, lint `0 errors`.

## Review Focus

1. **Inventory shorthand:** rows like `` `points_row_level_1`..`_5` ``, `` `levelup_text_mix_easy` / `_medium` / `_hard` `` and `` `points_text_badge_N` `` must cover `points_row_level_3`, `levelup_text_mix_hard`, `points_text_badge_12`. → Task 1 `inventoryExpandsShorthand`.
2. **Dynamic tags in source:** `"game_key_${…}"`, `"notice_${…}"`, `"${tagPrefix}_dialog"` are not literals and must not produce false failures. → Task 1 `ignoresTemplatedLiterals`.
3. **Dirty tree at publish:** an APK built from uncommitted code would carry a commit hash that does not describe it. Expected: the script refuses unless `--allow-dirty`, and then writes `<hash>+dirty` in the manifest. → Task 2 step 2 case (c).
4. **Re-publish within the same minute / existing file:** expected refusal, never overwrite (immutability). → Task 2 step 2 case (d).
5. **Phone and emulator both connected:** the script never installs anything; it only builds and copies. → Task 2 step 3 (no `adb` call in the script).

---

### Task 1: Selector inventory contract test

**Files:**
- Create: `androidApp/src/test/kotlin/com/kal9941/forca/SelectorInventoryTest.kt`
- Modify (only if the test finds drift): `.agents/PROJECT_CONTEXT.md` §10.x and §10.0 counts
- Modify: `.agents/PROJECT_CONTEXT.md` §1, `.agents/ROADMAP.md` §1, `README.md` summary line (test count, `[R-COUNT]`)

**Interfaces:**
- Produces: `SelectorInventory.patterns(markdown: String): List<Regex>` and `SelectorInventory.sourceTags(root: File): Set<String>` (internal object in the test file); Task 3 relies only on the test being green.

- [ ] **Step 1: Write the tests**

Working dir of the unit test is `androidApp/` (as in `FontFilesTest`): inventory at `File("../.agents/PROJECT_CONTEXT.md")`, sources under `File("src/main/kotlin")`.

```kotlin
@Test fun inventoryExpandsShorthand() {
    val p = SelectorInventory.patterns(File("../.agents/PROJECT_CONTEXT.md").readText())
    for (tag in listOf("points_row_level_3", "levelup_text_mix_hard", "points_text_badge_12",
                       "game_key_q", "game_text_hint_2", "notice_offline", "hint_button_cancel"))
        assertTrue(p.any { it.matches(tag) }, "inventory does not cover $tag")
    assertFalse(p.any { it.matches("game_key_1") })
}
@Test fun ignoresTemplatedLiterals() {
    val dir = createTempDirectory().toFile()
    File(dir, "A.kt").writeText("""val a = "game_key_${'$'}{k}"; val b = "home_button_play"; val c = "points_row_level_${'$'}n"""")
    assertEquals(setOf("home_button_play"), SelectorInventory.sourceTags(dir))
}
@Test fun everySourceTagIsInventoried() {
    val p = SelectorInventory.patterns(File("../.agents/PROJECT_CONTEXT.md").readText())
    val missing = SelectorInventory.sourceTags(File("src/main/kotlin")).filterNot { t -> p.any { it.matches(t) } }
    assertTrue(missing.isEmpty(), "tags missing from PROJECT_CONTEXT.md §10: $missing")
}
```

- [ ] **Step 2: Implement `SelectorInventory` in the same file**

`patterns`: take only the `## 10.` section up to the next `## ` heading; in each table row of a `### 10.1+` subsection, read the first cell's backticked tokens in order and turn each into a regex:
- token with `<…>` → skip (generic `<button tag>_loading` is covered by the `PrimaryButton` tag + `_loading`: add regex `[a-z]+_button_[a-z0-9_]+_loading`);
- token starting with `_` → suffix on the previous full token's stem (previous token minus its last `_segment`);
- `X`..`Y` (token followed by `..` and another token) → the last segment becomes a character range `[X-Y]` (`a`..`z`, `0`..`2`, `1`..`5`);
- a segment that is exactly `N` or `M` → `\d+`.

`sourceTags`: every string literal in `*.kt` under `root` matching `"(home|points|offline|game|hint|result|levelup|notice)_[a-z0-9_]*"` exactly (closing quote right after), excluding any that contains `$` or ends with `_`.

- [ ] **Step 3: Run the three tests**

Run: `./gradlew.bat :androidApp:testDevDebugUnitTest --tests 'com.kal9941.forca.SelectorInventoryTest'`
Expected: `inventoryExpandsShorthand` and `ignoresTemplatedLiterals` PASS. `everySourceTagIsInventoried` either PASSES or lists real drift.

- [ ] **Step 4: Fix drift in the inventory, not the code**

For each listed tag: add it to the right `PROJECT_CONTEXT.md` §10.x row (type and what it exposes, read from the composable) and update the §10.0 count. Rename a tag in code only if it breaks the `<screen>_<type>_<name>` convention — then record the rename for `T-001`'s "What changed". Re-run step 3 until green.

- [ ] **Step 5: Sync the canonical count**

Recount: `grep -rn "@Test" shared/src/commonTest androidApp/src/test | wc -l` (expected 88 = 85 + 3). Write it in `PROJECT_CONTEXT.md` §1 (androidApp row 10), `ROADMAP.md` §1 and the README summary line.

- [ ] **Step 6: Whole suite** — test command above, expected `BUILD SUCCESSFUL`.

---

### Task 2: `scripts/publish-apk.sh`

**Files:**
- Create: `scripts/publish-apk.sh` (same header/style as `scripts/listen-phone.sh`, `set -euo pipefail`)
- Modify: `.agents/AGENTS.md` §1.7 row (drop "not created yet"), README agents/scripts section if it lists scripts

**Interfaces:**
- Produces: `scripts/publish-apk.sh [--allow-dirty] T-NNN[ T-MMM…]` → prints the published path on its last stdout line; exit 1 with one-line reason on any refusal. Task 3 calls it.

- [ ] **Step 1: Implement the script**

Order of checks, each a refusal with exit 1:
1. at least one argument, each `T-[0-9]{3}`;
2. each id has a `- **ID:** \`T-NNN\`` line in `C:/Projetos/appium-jogo-forca/.agents/ROADMAP.md`;
3. `git status --porcelain` empty, unless `--allow-dirty` (then manifest commit = `<short hash>+dirty`);
4. target file does not exist yet.

Then: `./gradlew.bat :androidApp:assembleDevDebug` → copy `androidApp/build/outputs/apk/dev/debug/androidApp-dev-debug.apk` to `docs/apk/<label>_<YYYYMMDD-HHmm>.apk`, where `<label>` = ids sorted; 1 → `T-001`, 2 → `T-001+T-002`, 3+ consecutive → `T-001..T-003`, 3+ non-consecutive → joined with `+`. Append to `docs/apk/MANIFEST.md` (create with a header line if missing) one block:

```markdown
## T-001_20261213-1530.apk
- Commit: 354c979 · Built: 2026-12-13 15:30 · Flavor: devDebug · versionName 0.1.0
- Requests: T-001
- Changes since previous APK: <git log --oneline <previous manifest commit>..HEAD, or "first APK">
- SHA-256: <sha256sum of the copied file>
```

The script never calls `adb`.

- [ ] **Step 2: Check the refusal paths** (no APK is produced by any of them)

(a) `scripts/publish-apk.sh` → exit 1 "usage…" · (b) `scripts/publish-apk.sh T-999` → exit 1 "T-999 not found in appium-jogo-forca ROADMAP §6" · (c) with the tree dirty (any uncommitted file) `scripts/publish-apk.sh T-999` still fails on (b) first; after Task 3 step 1 exists, `scripts/publish-apk.sh T-001` on a dirty tree → exit 1 "working tree dirty (use --allow-dirty)" · (d) covered in Task 3 step 3.

- [ ] **Step 3: Confirm no device side effects**

Run: `grep -n "adb" scripts/publish-apk.sh` → Expected: no match.

---

### Task 3: First test request `T-001` + APK + docs

**Files:**
- Modify (additive, own block only): `C:/Projetos/appium-jogo-forca/.agents/ROADMAP.md` §6
- Create (via the script): `C:/Projetos/appium-jogo-forca/docs/apk/T-001_<stamp>.apk`, `MANIFEST.md`
- Modify: `.agents/ROADMAP.md` §1, §2, §3, §8 · `.agents/LOGS.md` §2 · `README.md` Roadmap · `.agents/PROJECT_CONTEXT.md` §1 phase line

**Interfaces:**
- Consumes: Task 1 green inventory; Task 2 `scripts/publish-apk.sh T-001`.

- [ ] **Step 1: Open `T-001`** replacing `- (none yet)` in the suite's §6 (format there):

- **ID:** `T-001`
- **Date / origin:** 2026-12-13 · app R1-07 (plan 3), commit `<hash>`
- **What changed:** R1 complete for a guest: Home, Points, Offline, Game, Hint dialog, Result, Level up; tags in `app-jogo-forca/.agents/PROJECT_CONTEXT.md` §10 (guarded by `SelectorInventoryTest`) <+ any rename from Task 1 step 4>.
- **Validate (guest, random words — no `P-06`):** (1) fresh install → Home shows `home_text_level` "Nível 1", `home_text_points`, `home_text_guest`; (2) Points → `points_row_level_1`..`_5`, `points_text_state_1` "Atual"; (3) Jogar → `game_text_category` non-empty, `game_text_errors_left` "5 erros restantes", `game_text_word` content description lists hidden letters; (4) a key turns disabled with state "certa"/"errada", a miss decrements errors left and `game_image_hangman` description; (5) hint: `game_button_hint` → `hint_dialog` → "Usar dica" shows `game_text_hint_0`, "Agora não" changes nothing; (6) kill the app mid-game → relaunch → Jogar resumes the same masked word and used keys; (7) play to the end by tapping letters → Result (`result_text_title` "Acertou!" or "Não foi dessa vez", `result_text_word`, `result_button_next`/`_home`); (8) airplane mode → Jogar → Offline (`offline_button_retry`), back online → retry reopens Game. **Out of scope:** win breakdown values, level up, accented reveal (need `P-06`, R2-01).
- **Status:** open

- [ ] **Step 2: Publish the APK**

Run (clean tree, after the operator commits Tasks 1–2, or `--allow-dirty` with the operator's OK): `scripts/publish-apk.sh T-001`
Expected: last line `…/appium-jogo-forca/docs/apk/T-001_2026MMDD-HHmm.apk`; `MANIFEST.md` block with SHA-256 equal to `sha256sum` of that file; `git -C ../appium-jogo-forca status --short` shows only `.agents/ROADMAP.md` and `docs/apk/MANIFEST.md` (the `.apk` is ignored).

- [ ] **Step 3: Immutability check** — run `scripts/publish-apk.sh T-001` again within the same minute → exit 1 "already exists"; the first file's SHA-256 is unchanged.

- [ ] **Step 4: Docs sync (`[R-SYNC]`, D-33)**

- `ROADMAP.md` §8 `P0-01`: add D-33 (text in this plan's Scope decisions). §2: R1 `[x] Appium contract (R1-07) — T-001 opened <date>, result belongs to the suite`; remove `R1-08` from R1 and append "signed AAB + internal track (was R1-08, D-33)" to `R2-05`. §3: drop rows R1-01..R1-08 (delivered/moved), `R2-05` summary gains "signed AAB". §8: fold `R1-08` body into `R2-05`; `R1-07` body notes deterministic words deferred to `P-06`. §1: R1 closed (7 of 7), queues `T-001` open, resume point R2.
- `PROJECT_CONTEXT.md` §1 phase line: R1 closed, R2 next.
- `LOGS.md` §2: one entry ≤ 3 lines (inventory test, publish script, `T-001` + APK SHA).
- `README.md` Roadmap: Plan 3 `[x]` renamed "Appium contract" (no Play), R1 `[x]`; R2 line gains "signed AAB, Play internal → production".
- Then `node .agents/lint-agents.js` → green, and `grep -c 'Ã'` on touched `.md` files shows no new mojibake (`AGENTS.md` §12).

- [ ] **Step 5: Whole suite** — test command above, expected `BUILD SUCCESSFUL`. Report: ready to commit (app repo + the two suite files), `T-001` result pending on the suite.
