# R1 Plan 1 — Bootstrap, guest session, Home and Points — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** An installable "Salve o Boneco" app on the operator's phone that opens as a guest on Supabase `dev` and shows Home and Points with the player's real level and points, in the approved notebook look, light and dark.

**Architecture:** Gradle multi-module: `shared` (Kotlin Multiplatform, Android target) owns models, Supabase access, error classification, guest session and screen-state loaders; `androidApp` owns Compose UI, theme, standard components, navigation and thin ViewModels. Everything the UI shows comes from a `StateFlow` built in `shared`.

**Tech Stack:** Gradle 9.9.3 wrapper · AGP 9.5.3 (`com.android.application`, `com.android.kotlin.multiplatform.library`) · Kotlin 2.5.0 (built-in Kotlin of AGP 9 for `androidApp`; `org.jetbrains.kotlin.multiplatform`, `plugin.compose`, `plugin.serialization`) · Compose BOM 2026.12.00, Material 3 · activity-compose 1.13.0 · lifecycle 2.11.1 · navigation-compose 2.10.2 · supabase-kt BOM 3.9.0 (`auth-kt`, `postgrest-kt`) · Ktor 3.6.2 (`ktor-client-okhttp`, `ktor-client-mock` for tests) · kotlinx-serialization 1.13.0 · coroutines 1.11.0 (+ `-test`) · core-ktx 1.19.1 · JUnit 4.13.2 · Turbine 1.2.1. If two of these refuse to build together, take the nearest compatible stable pair, and record the final set in `.agents/PROJECT_CONTEXT.md` §2.

**Spec:** `docs/superpowers/specs/2026-12-11-r1-app-design.md` (sections 5, 6.6, 8, 9, 10, 11). Mockups: canvas `P0-02` artboards `Main`, `Progress`, `Offline`, `GameDark` (dark palette).

**Out of this plan:** game screen, hint dialog, result, level up (plan 2, needs `F-001`); `publish-apk.sh`, first `T-NNN`, AAB (plan 3).

## Global Constraints

- `applicationId` / root package `com.kal9941.forca`; `dev` flavor adds `applicationIdSuffix = ".dev"` and app name "Salve o Boneco dev"; `prod` app name "Salve o Boneco".
- minSdk 26 · compileSdk 37 · targetSdk 37 · JVM toolchain 21.
- Supabase URL/anon key from Gradle properties `forca.<flavor>.supabaseUrl` / `forca.<flavor>.supabaseAnonKey` → `BuildConfig.SUPABASE_URL` / `SUPABASE_ANON_KEY`. A missing value fails that flavor's build with "Missing Gradle property forca.<flavor>.supabaseUrl". Never write `~/.gradle/gradle.properties` or `local.properties` (the operator does).
- Only the anon key ships; no service-role key anywhere (`grep -rn "service_role\|sb_secret_"` must be empty).
- UI text pt-BR, only in `androidApp/src/main/res/values/strings.xml`; code, comments, docs in English.
- No raw `Color(0x…)` outside `ui/theme/Color.kt`; no raw `.dp` for padding/margin outside `ui/theme/Spacing.kt`/`Buttons`; no `fontSize`/`FontWeight` in screens (`[R-UISTD]`).
- Palette light (P0-02): paper `#F6F3EA`, ruled line `#E3E8F3`, ink `#1B2A4A`, muted text `#5B6478`, secondary text `#4A5468`, surface `#FFFFFF`, track `#E6EAF3`, primary `#2F5BD3`, points `#A2480A`, success `#1E7B4C`, error `#B3261E`, current-level tint `#EAF0FF`, border light `#D5DAE5`.
- Palette dark (P0-02 `GameDark`): paper `#121726`, ruled line `#1B2236`, ink `#E9ECF5`, muted `#A3AAC0`, surface `#1C2236`, outline `#5A6380`, points text `#FFC796` on `#3A2614`, success text `#8FE0B4` on `#123A28` border `#3FA372`.
- Fonts bundled in `res/font`: Fredoka (500/600/700, titles, letters, buttons) and Nunito (400/600/700/800, text) — both SIL OFL from Google Fonts; license files in `androidApp/src/main/assets/licenses/`.
- Every interactive/asserted element has a tag `<screen>_<type>_<name>`; root `semantics { testTagsAsResourceId = true }`; dialogs set it on their own root.
- Logcat: one line per Supabase call, tag `Forca`, `"<op> <name> -> <status> (<ms> ms)"`; never body, token, key.
- `catch` blocks rethrow `CancellationException` first.
- **Commits:** the operator commits; each task ends at a **checkpoint** (all checks green, files listed), never `git commit` unless the operator asks (`AGENTS.md` `[R-PUSH]`). `git add` by named file only.
- Builds install only on the phone: `adb -s <serial> install -r androidApp/build/outputs/apk/dev/debug/androidApp-dev-debug.apk` (serial: `192.168.1.108:5555` on Wi-Fi or `FQ9TZPT86H8DZ5Z5` on USB).

## Review Focus

1. **Cold start without network** → the app must show the Offline screen ("Sem conexão" + "Tentar de novo"), never crash or spin forever; retry with network goes to Home. (Task 5 test `ensureOfflineGivesOfflineState`, Task 6 test `offlineThenRetryLoadsHome`.)
2. **Supabase session expired/invalid at launch** (refresh fails with 401/400) → sign in anonymously again instead of an endless error. (Task 5 test `invalidStoredSessionSignsInAgain`.)
3. **Player at the top level (L5, ≥ 1500 pts)** → no "next level" text, full bar, no division by zero. (Task 4 test `topLevelHasNoNext`.)
4. **Config tables return levels out of order or a missing level** → progress still computed from sorted thresholds; a missing level row never crashes. (Task 4 test `unsortedLevelsAreSorted`.)
5. **Rotation / process death on Home** → the screen reloads from `shared` without double sign-in (a second `ensure()` while one runs joins it). (Task 5 test `concurrentEnsureSignsInOnce`.)

---

### Task 1: Gradle skeleton that installs on the phone

**Files:**
- Create: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties` (only `org.gradle.jvmargs`, `android.useAndroidX=true`, `kotlin.code.style=official` — no secrets), `gradle/libs.versions.toml`, wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/*`)
- Create: `shared/build.gradle.kts`, `shared/src/commonMain/kotlin/com/kal9941/forca/shared/Platform.kt`, `shared/src/commonTest/kotlin/com/kal9941/forca/shared/PlatformTest.kt`
- Create: `androidApp/build.gradle.kts`, `androidApp/src/main/AndroidManifest.xml`, `androidApp/src/main/kotlin/com/kal9941/forca/MainActivity.kt`, `androidApp/src/main/kotlin/com/kal9941/forca/ForcaApp.kt`, `androidApp/src/main/res/values/strings.xml`, launcher icon placeholders (adaptive icon, paper background + ink stickman vector)
- Modify: `.gitignore` (add `build/`, `.gradle/`, `local.properties`, `*.keystore`, `logs-phone/`, `.idea/`, `*.iml`, `.kotlin/`)

**Interfaces:**
- Produces: `BuildConfig.SUPABASE_URL: String`, `BuildConfig.SUPABASE_ANON_KEY: String` in `com.kal9941.forca`; `ForcaApp : Application`; `MainActivity` calling `setContent { Box(Modifier.semantics { testTagsAsResourceId = true }) { … } }`.

- [ ] **Step 1:** Generate the wrapper: `gradle wrapper --gradle-version 9.9.3` in the repo root. Expected: `gradlew.bat --version` prints `Gradle 9.9.3`.
- [ ] **Step 2: Write the failing test** `shared/src/commonTest/.../PlatformTest.kt`:
```kotlin
class PlatformTest {
    @Test fun appNameIsSaveTheStickman() = assertEquals("Save the Stickman", APP_NAME_EN)
}
```
- [ ] **Step 3:** Run `gradlew.bat :shared:allTests` → FAIL (`APP_NAME_EN` unresolved) — proves the KMP test task runs.
- [ ] **Step 4:** Add `const val APP_NAME_EN = "Save the Stickman"` in `Platform.kt`; build files with the catalog, flavors `dev`/`prod` in dimension `env`, `buildConfig = true`, the property check from Global Constraints (in `androidApp/build.gradle.kts`, evaluated per variant, so `prod` may stay unset while building `dev`), manifest `android:label="@string/app_name"`, `windowSoftInputMode="adjustResize"`, `INTERNET` permission.
- [ ] **Step 5:** Run `gradlew.bat :shared:allTests :androidApp:assembleDevDebug` → PASS / BUILD SUCCESSFUL. If `forca.dev.*` is not set yet, the build must stop with the "Missing Gradle property" message — ask the operator to add both lines to `~/.gradle/gradle.properties`, then rerun.
- [ ] **Step 6:** Install on the phone (Global Constraints command) and open it: a blank paper-colored screen titled by the launcher "Salve o Boneco dev". `adb -s <serial> shell monkey -p com.kal9941.forca.dev 1` → no crash in `adb logcat -d -s AndroidRuntime`.
- [ ] **Step 7: Checkpoint** — files above.

### Task 2: Theme, fonts and standard components

**Files:**
- Create in `androidApp/src/main/kotlin/com/kal9941/forca/ui/theme/`: `Color.kt` (both palettes), `Type.kt` (Fredoka/Nunito `FontFamily`, M3 `Typography`), `Spacing.kt` (`xs 4, sm 8, md 12, lg 16, xl 24, xxl 32` dp), `Buttons.kt` (`height 54.dp`, `heightHero 56.dp`, `compact 48.dp`, `radius 16.dp`), `Theme.kt` (`ForcaTheme(darkTheme = isSystemInDarkTheme())`, extra colors via `LocalForcaColors`: `points`, `pointsContainer`, `success`, `successContainer`, `ruled`, `muted`)
- Create: `androidApp/src/main/res/font/` (fredoka_medium/semibold/bold, nunito_regular/semibold/bold/extrabold `.ttf`), `androidApp/src/main/assets/licenses/OFL-Fredoka.txt`, `OFL-Nunito.txt`
- Create in `ui/components/`: `Standards.kt` (`PrimaryButton`, `SecondaryButton`, `TextButtonStd`, `StandardCard`, `StandardDialog`, `ScreenHeader` with back arrow), `RuledPaper.kt` (`Modifier.ruledPaper()` drawing the 32 dp lines), `Loading.kt` (`LoadingScreen(tag)`, `LoadingSection(tag)`), `Notices.kt` (`NoticeHost`, `Notices.success/info/offline/error`), `HangmanFigure.kt` (Canvas drawing of the stickman with `partsLeft: Int` 0..5, erased parts dashed; R1 Home uses 5)
- Create: `androidApp/src/main/kotlin/com/kal9941/forca/navigation/Transitions.kt` (`forwardEnter/forwardExit/backEnter/backExit`, 150 ms `FastOutSlowInEasing`, previous recedes 1/4 and fades)
- Create: `androidApp/src/test/kotlin/com/kal9941/forca/ui/theme/ContrastTest.kt`, `docs/USER_MESSAGES.md`
- Modify: `.agents/AGENTS.md` §13 only if a component not listed there is created (same checkpoint).

**Interfaces:**
- Produces: `@Composable fun ForcaTheme(content: @Composable () -> Unit)`; `PrimaryButton(text: String, onClick: () -> Unit, tag: String, modifier: Modifier = Modifier, loading: Boolean = false)`; `SecondaryButton(text, onClick, tag, modifier)`; `StandardCard(modifier, content: @Composable ColumnScope.() -> Unit)`; `ScreenHeader(title: String?, onBack: () -> Unit, backTag: String, trailing: @Composable RowScope.() -> Unit = {})`; `HangmanFigure(partsLeft: Int, size: Dp, tag: String)`; `LoadingScreen(tag: String)`; `NoticeHost(state: NoticeState)`; `fun contrastRatio(fg: Color, bg: Color): Double` in `Color.kt`.

- [ ] **Step 1: Write the failing test** `ContrastTest`:
```kotlin
@Test fun lightTextPairsPassAA() {
    assertTrue(contrastRatio(Ink, Paper) >= 4.5); assertTrue(contrastRatio(Muted, Paper) >= 4.5)
    assertTrue(contrastRatio(Points, Surface) >= 4.5); assertTrue(contrastRatio(Color.White, Primary) >= 4.5)
}
@Test fun darkTextPairsPassAA() {
    assertTrue(contrastRatio(InkDark, PaperDark) >= 4.5); assertTrue(contrastRatio(MutedDark, PaperDark) >= 4.5)
    assertTrue(contrastRatio(PointsTextDark, PointsContainerDark) >= 4.5)
}
```
- [ ] **Step 2:** `gradlew.bat :androidApp:testDevDebugUnitTest --tests "*ContrastTest"` → FAIL (unresolved).
- [ ] **Step 3:** Implement `Color.kt` (WCAG relative luminance) and the rest of the files above. Fonts: download the static TTFs from the Google Fonts repository (`github.com/google/fonts`, `ofl/fredoka`, `ofl/nunito`) into `res/font`, plus each `OFL.txt`. `StandardDialog` applies `testTagsAsResourceId` on its root (`AGENTS.md` §8). `USER_MESSAGES.md`: table `| Key | Text (pt-BR) | Where |` with `notice_offline` "Sem conexão. Tente de novo.", `error_generic` "Não deu pra carregar: tente de novo.", `error_session` "Não deu pra entrar: tente de novo.".
- [ ] **Step 4:** Rerun → PASS. A pair that fails is fixed by darkening the token in `Color.kt` and noting it in `PROJECT_CONTEXT.md` §2, never by skipping the assert.
- [ ] **Step 5: Checkpoint.**

### Task 3: Supabase client, logging and error classification (`shared/core`)

**Files:**
- Create in `shared/src/commonMain/kotlin/com/kal9941/forca/shared/core/`: `AppError.kt`, `ErrorClassifier.kt`, `ForcaLog.kt` (`expect object ForcaLog { fun call(op: String, name: String, status: String, ms: Long) }`, `actual` in `androidMain` using `android.util.Log` tag `Forca`), `SupabaseFactory.kt`, `Timed.kt`
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/core/ErrorClassifierTest.kt`

**Interfaces:**
- Produces: `sealed class AppError : Exception { data object Offline; data object Unauthorized; data class Contract(val code: String); data class Unknown(val detail: String) }`; `fun classify(t: Throwable): AppError` (throws `t` back when it is a `CancellationException`); `fun createSupabase(url: String, anonKey: String): SupabaseClient` (installs `Auth`, `Postgrest`); `suspend fun <T> timed(op: String, name: String, block: suspend () -> T): T` (logs via `ForcaLog`, maps failures with `classify`, rethrows `AppError`).

- [ ] **Step 1: Write the failing tests:**
```kotlin
@Test fun ioErrorIsOffline() = assertEquals(AppError.Offline, classify(kotlinx.io.IOException("x")))
@Test fun httpRequestTimeoutIsOffline() = assertEquals(AppError.Offline, classify(HttpRequestTimeoutException("u", 1)))
@Test fun cancellationIsRethrown() { assertFailsWith<CancellationException> { classify(CancellationException("c")) } }
@Test fun restErrorWithCodeIsContract() = assertEquals(AppError.Contract("P0001"), classify(restException(code = "P0001", status = 400)))
@Test fun status401IsUnauthorized() = assertEquals(AppError.Unauthorized, classify(restException(code = null, status = 401)))
@Test fun anythingElseIsUnknown() = assertTrue(classify(IllegalStateException("boom")) is AppError.Unknown)
```
(`restException(...)` = a test helper building supabase-kt's `RestException` subtype the library throws for PostgREST errors — use the class the installed version exposes; check its constructor in the library sources.)
- [ ] **Step 2:** `gradlew.bat :shared:allTests` → FAIL.
- [ ] **Step 3:** Implement. Ktor's `UnresolvedAddressException`/`ConnectException` count as `Offline`. `Unknown.detail` holds the exception class name only (no message: it may contain data).
- [ ] **Step 4:** Rerun → PASS.
- [ ] **Step 5: Checkpoint.**

### Task 4: Config and profile repositories, level progress (`B-001`)

**Files:**
- Create in `shared/src/commonMain/kotlin/com/kal9941/forca/shared/config/`: `ConfigModels.kt`, `ConfigRepository.kt`; in `.../profile/`: `Profile.kt`, `ProfileRepository.kt`, `LevelProgress.kt`
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/config/ConfigParsingTest.kt`, `.../profile/LevelProgressTest.kt`, `.../profile/ProfileRepositoryTest.kt` (Ktor `MockEngine`)
- Modify: `.agents/PROJECT_CONTEXT.md` §8 (rows: `ConfigRepository` → `select level_config, game_rules, difficulty_points, categories`; `ProfileRepository` → `select profiles` own row)

**Interfaces:**
- Consumes: `timed`, `AppError` (Task 3).
- Produces (column names exactly as `bd-jogo-forca` migration `20261211213140_core_schema.sql`, `@SerialName` snake_case):
  - `data class LevelConfig(val level: Int, val minPoints: Int, val easyPct: Int, val mediumPct: Int, val hardPct: Int, val maxHints: Int)`
  - `data class GameRules(val maxErrors: Int, val errorBonus: Int, val maxErrorBonus: Int, val hintCost: Int, val minSolvedPoints: Int, val dailyMultiplier: Int)`
  - `data class DifficultyPoints(val difficulty: String, val basePoints: Int)`
  - `data class GameConfig(val levels: List<LevelConfig>, val rules: GameRules, val difficulty: List<DifficultyPoints>)`
  - `class ConfigRepository(client: SupabaseClient) { suspend fun load(): GameConfig }` (cached in memory after the first success)
  - `data class Profile(val totalPoints: Int, val level: Int)`; `class ProfileRepository(client: SupabaseClient) { suspend fun mine(): Profile }` (select own row; RLS returns only it)
  - `data class LevelProgress(val level: Int, val points: Int, val nextLevel: Int?, val nextMinPoints: Int?, val missing: Int, val fraction: Float)`; `fun levelProgress(points: Int, levels: List<LevelConfig>): LevelProgress`

- [ ] **Step 1: Write the failing tests** — `LevelProgressTest` with the D-17 thresholds `0,100,300,700,1500`:
```kotlin
@Test fun midLevelTwo() = assertEquals(LevelProgress(2, 140, 3, 300, 160, 0.2f), levelProgress(140, levels))   // Home mockup
@Test fun levelTwoAt164() = assertEquals(136, levelProgress(164, levels).missing)                             // Points mockup
@Test fun exactThresholdStartsLevel() = assertEquals(3, levelProgress(300, levels).level)
@Test fun topLevelHasNoNext() { val p = levelProgress(2000, levels); assertNull(p.nextLevel); assertEquals(0, p.missing); assertEquals(1f, p.fraction) }
@Test fun unsortedLevelsAreSorted() = assertEquals(2, levelProgress(140, levels.shuffled(Random(1))).level)
@Test fun emptyLevelsIsLevelOne() = assertEquals(1, levelProgress(50, emptyList()).level)
```
`ConfigParsingTest`: decode JSON samples with the db's column names (`[{"level":1,"min_points":0,"easy_pct":80,"medium_pct":20,"hard_pct":0,"max_hints":3}]`, the single `game_rules` row `{"id":true,"max_errors":5,"error_bonus":3,"max_error_bonus":15,"hint_cost":5,"min_solved_points":1,"daily_multiplier":2}`, `difficulty_points` 10/20/30) and assert every field. `ProfileRepositoryTest`: `MockEngine` answering `[{"user_id":"…","total_points":140,"level":2,"created_at":"…"}]` → `Profile(140, 2)`; answering an IO failure → `AppError.Offline`.
- [ ] **Step 2:** `gradlew.bat :shared:allTests` → FAIL.
- [ ] **Step 3:** Implement. Level of a player = the `profiles.level` value from the db (authoritative); `levelProgress` is display-only and derives `nextLevel` from the sorted thresholds. JSON decoding with `ignoreUnknownKeys = true`.
- [ ] **Step 4:** Rerun → PASS.
- [ ] **Step 5: Checkpoint** (code + `PROJECT_CONTEXT.md` §8; the live read is verified in Task 6 Step 5).

### Task 5: Guest session and app container

**Files:**
- Create: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/auth/GuestSession.kt`, `.../auth/AuthGateway.kt`
- Create: `androidApp/src/main/kotlin/com/kal9941/forca/AppContainer.kt`
- Modify: `ForcaApp.kt` (builds `AppContainer` in `onCreate`)
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/auth/GuestSessionTest.kt`

**Interfaces:**
- Consumes: `createSupabase`, `classify`, `AppError` (Task 3); `ConfigRepository`, `ProfileRepository` (Task 4).
- Produces:
  - `interface AuthGateway { suspend fun awaitRestored(): Boolean /* true = valid session */; suspend fun signInAnonymously() }` with `SupabaseAuthGateway(client)` (uses `auth.awaitInitialization()` / `currentSessionOrNull()` and `auth.signInAnonymously()`)
  - `sealed interface SessionState { data object Loading; data object Ready; data class Failed(val error: AppError) }`
  - `class GuestSession(gateway: AuthGateway) { val state: StateFlow<SessionState>; suspend fun ensure(): SessionState }` — concurrent callers share one in-flight attempt (`Mutex`).
  - `class AppContainer(context: Context) { val supabase; val session: GuestSession; val config: ConfigRepository; val profile: ProfileRepository }`

- [ ] **Step 1: Write the failing tests** (fake `AuthGateway` counting calls):
```kotlin
@Test fun restoredSessionDoesNotSignIn() = runTest { val g = FakeGateway(restored = true); assertEquals(SessionState.Ready, GuestSession(g).ensure()); assertEquals(0, g.signIns) }
@Test fun noSessionSignsInAnonymously() = runTest { val g = FakeGateway(restored = false); GuestSession(g).ensure(); assertEquals(1, g.signIns) }
@Test fun invalidStoredSessionSignsInAgain() = runTest { val g = FakeGateway(restoreThrows = AppError.Unauthorized); assertEquals(SessionState.Ready, GuestSession(g).ensure()); assertEquals(1, g.signIns) }
@Test fun ensureOfflineGivesOfflineState() = runTest { val g = FakeGateway(restored = false, signInThrows = AppError.Offline); assertEquals(SessionState.Failed(AppError.Offline), GuestSession(g).ensure()) }
@Test fun concurrentEnsureSignsInOnce() = runTest { val g = FakeGateway(restored = false, delayMs = 50); val s = GuestSession(g); awaitAll(async { s.ensure() }, async { s.ensure() }); assertEquals(1, g.signIns) }
```
- [ ] **Step 2:** `gradlew.bat :shared:allTests` → FAIL.
- [ ] **Step 3:** Implement. Before coding the gateway, confirm anonymous sign-ins are enabled on `dev` (db R1-01 / `B-001`); if not → open an `F-NNN` (`[R-DBREQ]`) and stop this task.
- [ ] **Step 4:** Rerun → PASS.
- [ ] **Step 5: Checkpoint.**

### Task 6: Home screen with real data

**Files:**
- Create: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/home/HomeLoader.kt`
- Create: `androidApp/src/main/kotlin/com/kal9941/forca/ui/screens/home/HomeScreen.kt`, `HomeViewModel.kt`
- Create: `androidApp/src/main/kotlin/com/kal9941/forca/navigation/ForcaNavHost.kt` (`@Serializable` routes `Start`, `Home`, `Points`, `Offline`; `Start` shows `LoadingScreen("start_loading")` until `session.ensure()`)
- Modify: `MainActivity.kt` (`ForcaTheme { NoticeHost; ForcaNavHost(container) }`), `strings.xml`
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/home/HomeLoaderTest.kt`

**Interfaces:**
- Consumes: `GuestSession`, `ConfigRepository`, `ProfileRepository`, `levelProgress`, `AppError`.
- Produces:
  - `sealed interface HomeState { data object Loading; data class Ready(val progress: LevelProgress); data object Offline; data class Error(val error: AppError) }`
  - `class HomeLoader(session: GuestSession, config: ConfigRepository, profile: ProfileRepository) { val state: StateFlow<HomeState>; suspend fun load() }`

- [ ] **Step 1: Write the failing tests** (fakes for the three dependencies):
```kotlin
@Test fun readyWithProgress() = runTest { loader(profile = Profile(140, 2)).apply { load(); assertEquals(HomeState.Ready(levelProgress(140, levels)), state.value) } }
@Test fun sessionOfflineIsOffline() = runTest { loader(session = failing(AppError.Offline)).apply { load(); assertEquals(HomeState.Offline, state.value) } }
@Test fun offlineThenRetryLoadsHome() = runTest { val p = FlakyProfile(failFirst = AppError.Offline); loader(profile = p).apply { load(); assertEquals(HomeState.Offline, state.value); load(); assertTrue(state.value is HomeState.Ready) } }
@Test fun contractErrorIsError() = runTest { loader(profile = failing(AppError.Contract("42501"))).apply { load(); assertTrue(state.value is HomeState.Error) } }
```
- [ ] **Step 2:** `gradlew.bat :shared:allTests` → FAIL.
- [ ] **Step 3:** Implement `HomeLoader`, then `HomeScreen` per the `Main` artboard: ruled paper; `HangmanFigure(partsLeft = 5, size = 170.dp, tag = "home_image_hangman")`; title `@string/app_name_display` "Salve o Boneco" (Fredoka bold); subtitle "Adivinhe a palavra antes que o boneco suma."; progress `StandardCard` with "Nível %d" (`home_text_level`), "%d pts" in points color (`home_text_points`), bar (`home_progress_level`), "Faltam %1$d pts para o nível %2$d" or, at the top level, "Nível máximo alcançado" (`home_text_missing`); `PrimaryButton` "Jogar" (`home_button_play`, disabled with supporting text "Chega na próxima versão" until plan 2); `SecondaryButton` "Ver pontos e níveis" (`home_button_points`); footer "Jogando como convidado" (`home_text_guest`). `Offline` state navigates to `Offline`; `Error` shows `Notices.error` with `error_generic` and keeps a retry. The ViewModel only exposes `HomeLoader.state` and calls `load()` in `init` and on resume.
- [ ] **Step 4:** Rerun tests → PASS; `gradlew.bat :androidApp:assembleDevDebug lint` → BUILD SUCCESSFUL, no new lint errors.
- [ ] **Step 5:** Install and open on the phone; `adb -s <serial> logcat -d -s Forca` shows `auth signInAnonymously -> 200`, `select profiles -> 200`, `select level_config -> 200` (first run) and Home shows "Nível 1 · 0 pts · Faltam 100 pts para o nível 2". Second launch: no sign-in line (session restored).
- [ ] **Step 6:** Phone in airplane mode, clear app data, open → Offline screen; airplane off, "Tentar de novo" → Home.
- [ ] **Step 7: Checkpoint.**

### Task 7: Points and Offline screens, inventory, docs

**Files:**
- Create: `androidApp/src/main/kotlin/com/kal9941/forca/ui/screens/points/PointsScreen.kt`, `PointsViewModel.kt`; `.../ui/screens/offline/OfflineScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/points/PointsRows.kt`
- Create: `scripts/listen-phone.sh`, `README.md`
- Modify: `ForcaNavHost.kt`, `strings.xml`, `.agents/PROJECT_CONTEXT.md` §1 (3 screens, test count), §2 (final versions), §10 (subsections Home, Points, Offline + §10.0 rows), `.agents/ROADMAP.md` §1–§2 (`R1-01`, `R1-04` `[x]` only after Step 6 on the phone), `.agents/LOGS.md` §2
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/points/PointsRowsTest.kt`

**Interfaces:**
- Consumes: `GameConfig`, `Profile`, `levelProgress`.
- Produces: `enum class LevelRowState { Done, Current, Locked }`; `data class LevelRow(val level: Int, val minPoints: Int, val easyPct: Int, val mediumPct: Int, val hardPct: Int, val vaguerHints: Boolean, val state: LevelRowState)`; `fun pointsRows(profile: Profile, config: GameConfig): List<LevelRow>` (`vaguerHints = maxHints < 3`).

- [ ] **Step 1: Write the failing tests:**
```kotlin
@Test fun levelTwoMarksRows() = assertEquals(listOf(Done, Current, Locked, Locked, Locked), pointsRows(Profile(164, 2), config).map { it.state })
@Test fun vaguerHintsFromLevelFour() = assertEquals(listOf(false, false, false, true, true), pointsRows(Profile(0, 1), config).map { it.vaguerHints })
```
- [ ] **Step 2:** `gradlew.bat :shared:allTests` → FAIL.
- [ ] **Step 3:** Implement `pointsRows`, then `PointsScreen` per the `Progress` artboard: `ScreenHeader("Pontos e níveis", backTag = "points_button_back")`; progress card (`points_text_level`, `points_text_points`, `points_progress_level`, `points_text_missing`); list of 5 rows (`points_row_level_1`..`_5`) with title "Nível %1$d · %2$d pts", mix "Fáceis %d%% · Médias %d%% · Difíceis %d%%" omitting 0 % parts, "· dicas mais vagas" when `vaguerHints`, state "Concluído"/"Atual"/"Bloqueado"; "Como ganhar pontos" text built from `GameConfig` values ("Fácil %1$d · Média %2$d · Difícil %3$d, mais %4$d por erro que sobrar. Cada dica custa %5$d. Errar a palavra vale 0, você nunca perde pontos."). The mockup's "23 palavras acertadas" is left out until `F-001` delivers the count. `OfflineScreen` per the `Offline` artboard: icon, "Sem conexão", "A partida precisa de internet para valer pontos. Sua palavra fica guardada e continua de onde parou.", `PrimaryButton` "Tentar de novo" (`offline_button_retry`), footer "Treino sem internet chega numa próxima versão." (`offline_text_footer`). `listen-phone.sh`: loops `adb -s "${ANDROID_SERIAL:?}" logcat -s Forca` appending to `logs-phone/phone.log`, reconnecting every 5 s on failure.
- [ ] **Step 4:** Rerun tests → PASS; `gradlew.bat :shared:allTests :androidApp:testDevDebugUnitTest :androidApp:assembleDevDebug lint` → all green.
- [ ] **Step 5:** README per `AGENTS.md` §7 (English; title "# 🪢 Save the Stickman — casual hangman for Android (pt-BR UI)"; Language Note; summary line with the canonical `@Test` count; "Project status" block in `🔮 Roadmap` per §11); `node .agents/lint-agents.js` → OK.
- [ ] **Step 6:** Install on the phone: Home → "Ver pontos e níveis" → Points with 5 rows, current = level 1; back → Home (slide transition both ways); dark theme on the phone → paper `#121726`, all text readable. `uiautomator dump` on Home and Points (`adb -s <serial> exec-out uiautomator dump /dev/tty`) lists `home_button_play`, `home_text_points`, `points_row_level_1`… as `resource-id`.
- [ ] **Step 7: Checkpoint** — report to the operator what is ready to commit (`[R-TOUCHED]`), with the `@Test` count.
