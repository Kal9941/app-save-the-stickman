# R2 Plan 1 — QA Login and Accounts Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Let the suite sign in with the dev QA account (and back to a guest) through intent extras, then let a player link their guest to Google, switch to a Google account that already has progress (D-34), and sign out back to a fresh guest.

**Architecture:** `GuestSession` grows into the single owner of "who is signed in": it applies a pending QA command before its next `ensure()`, and a new `AccountSession` in `shared/auth/` runs the Google link/switch/sign-out decisions over the `AuthGateway` seam. The Android side only supplies a Google ID token (`GoogleIdTokenSource`, Credential Manager) and renders the outcomes with standard components.

**Tech Stack:** Kotlin 2.5, KMP `shared`, supabase-kt 3.9 Auth (`signInWith(Email)`, `linkIdentityWithIdToken`, `signInWith(IDToken)`, `signOut`), AndroidX Credential Manager + Google ID library, Compose M3, coroutines-test.

**Spec:** `docs/superpowers/specs/2026-12-13-r2-accounts-rankings-design.md` (§2, §5 artboards 11–14/20–21, §6.1–§6.3, §6.7, §7 F-004, §9, §10). Mockups: canvas `TwoWbQTac9YH4pf8jhGjMk`, page "R2 · contas e rankings".

## Global Constraints

- Everything in R1 plans' Global Constraints still holds: `[R-UISTD]` (theme tokens only, standard components, `Spacing.*`), pt-BR strings in `strings.xml` + `docs/USER_MESSAGES.md`, English code/comments, every `catch` rethrows `CancellationException`, one Logcat line per Supabase call (tag `Forca`, never body/token/password/email).
- QA login only when `BuildConfig.QA_LOGIN_ENABLED` (`true` in `dev`, `false` in `prod`). Extras: `qa_email` + `qa_password` → email sign-in; `qa_guest=true` → fresh anonymous guest. Credentials never logged: the line is `QA login -> ok` or the exception class.
- Auth errors are mapped by code, never by message: `identity_already_exists` → `IdentityInUse`.
- D-34 dialog copy (verbatim): title "Essa conta já tem progresso"; body "Entrar nela descarta o progresso deste convidado (%1$d pts). O progresso da conta Google continua como está."; buttons "Entrar e descartar" (danger) / "Cancelar", stacked.
- Logout dialog copy: title "Sair da conta?"; body "Você volta a jogar como um convidado novo. Seu progresso continua salvo na conta Google."; "Ficar" / "Sair" (danger).
- Switch without asking only when the guest has `totalPoints == 0` and no open game (`profiles.has_open_game`, F-004).
- Tags `<screen>_<type>_<name>`; new prefixes `account`, `logout` go into `SelectorInventoryTest`'s `screens` list and `PROJECT_CONTEXT.md` §10 in the same change (`[R-SELECTOR]`).
- `[R-APKUPDATE]`: each deliverable ends with a `T-NNN` in `appium-jogo-forca/.agents/ROADMAP.md` §6 and `scripts/publish-apk.sh` from a clean tree (ask the operator to commit first, as in R1 plan 3).
- No commit inside the plan without the operator's request (`[R-PUSH]`).

**Test command (whole suite, last step of every code task):**
`./gradlew.bat :shared:allTests :androidApp:testDevDebugUnitTest :androidApp:assembleDevDebug :androidApp:lintDevDebug`
Expected: `BUILD SUCCESSFUL`, lint `0 errors`.

## Review Focus

1. **Suite relaunches the running app with new extras** (`mobile: startActivity` reuses the task): the new command must apply, not be ignored because the session is already `Ready`. → Task 1 `qaCommandAppliesWhenAlreadyReady` + `onNewIntent` → `recreate()`.
2. **QA extras on a `prod` build:** ignored completely, normal guest flow. → Task 1 `qaExtrasIgnoredWhenDisabled`.
3. **Google token expires while the D-34 dialog is open:** confirm must request a fresh token, never reuse a stale one blindly. → Task 2 `confirmSwitchRequestsFreshToken`.
4. **Sign out with no network:** the player stays signed in with a notice; never left without a session. → Task 2 `signOutOfflineKeepsAccount`.
5. **Guest with 0 points but a game in progress:** must see the D-34 warning. → Task 2 `openGameWithZeroPointsAsksToConfirm`.

---

### Task 1: QA login hook (D-36) + first R2 APK

**Files:**
- Create: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/auth/QaCommand.kt`
- Modify: `shared/.../auth/AuthGateway.kt` (+ `SupabaseAuthGateway`), `shared/.../auth/GuestSession.kt`
- Modify: `androidApp/build.gradle.kts` (`QA_LOGIN_ENABLED`), `androidApp/.../MainActivity.kt`, `res/values/strings.xml`, `docs/USER_MESSAGES.md`
- Test: `shared/src/commonTest/.../auth/QaCommandTest.kt`, `GuestSessionTest.kt` (extend `FakeGateway`)

**Interfaces:**
- Produces: `sealed interface QaCommand { data class Login(val email: String, val password: String); data object Guest }`; `fun parseQaCommand(extras: Map<String, String?>, enabled: Boolean): QaCommand?`; `AuthGateway.signInWithEmail(email: String, password: String)`, `AuthGateway.signOut()` (server sign-out, falls back to local clear); `GuestSession.request(command: QaCommand)` (applied by the next `ensure()`, even when `Ready`); `SessionState.Failed` carries `AppError` as today.

- [ ] **Step 1: Write the failing tests**

```kotlin
@Test fun qaExtrasIgnoredWhenDisabled() =
    assertNull(parseQaCommand(mapOf("qa_email" to "a@b.c", "qa_password" to "x"), enabled = false))
@Test fun loginNeedsBothExtras() {
    assertEquals(QaCommand.Login("a@b.c", "x"), parseQaCommand(mapOf("qa_email" to "a@b.c", "qa_password" to "x"), true))
    assertNull(parseQaCommand(mapOf("qa_email" to "a@b.c"), true))
}
@Test fun guestExtraWinsOverLogin() =
    assertEquals(QaCommand.Guest, parseQaCommand(mapOf("qa_guest" to "true", "qa_email" to "a@b.c", "qa_password" to "x"), true))
// GuestSessionTest
@Test fun qaLoginReplacesStoredSession()      // restored = true; request(Login) → ensure() == Ready; signOuts == 1, emailSignIns == 1, signIns == 0
@Test fun qaGuestCreatesFreshGuest()          // restored = true; request(Guest) → signOuts == 1, signIns == 1
@Test fun qaCommandAppliesWhenAlreadyReady()  // ensure() → Ready; request(Login); ensure() → emailSignIns == 1
@Test fun qaLoginFailureFallsBackToGuest()    // emailThrows = Unknown → ensure() == Ready, signIns == 1, lastQaError == AppError.Unknown
```

- [ ] **Step 2: Run them** — `./gradlew.bat :shared:allTests --tests '*QaCommandTest' --tests '*GuestSessionTest'` → FAIL (unresolved `parseQaCommand`, `request`).

- [ ] **Step 3: Implement**
  - `parseQaCommand`: null when `!enabled`; `qa_guest == "true"` → `Guest`; both `qa_email`/`qa_password` non-blank → `Login`; else null.
  - `GuestSession`: `@Volatile private var pending: QaCommand?`; `request()` sets it and resets state to `Loading` under the mutex; `ensure()` takes `pending` first: `Login` → `signOut()` then `signInWithEmail` (failure → `lastQaError = classify(t)`, then `signInAnonymously()`); `Guest` → `signOut()` then `signInAnonymously()`. Expose `val lastQaError: AppError?` (read once by the UI for the notice).
  - `SupabaseAuthGateway.signInWithEmail` via `client.auth.signInWith(Email) { email = …; password = … }` wrapped in `timed("auth", "qaLogin")`; `signOut()` = `client.auth.signOut()` with `classify` → on failure `clearSession()`.
  - `androidApp/build.gradle.kts`: `buildConfigField("boolean", "QA_LOGIN_ENABLED", "true")` in `dev`, `"false"` in `prod`.
  - `MainActivity`: before `setContent`, `parseQaCommand(intent.extras → map of the three keys, BuildConfig.QA_LOGIN_ENABLED)?.let(container.session::request)`; `onNewIntent(intent)`: `setIntent(intent)`, same parse, and if a command was found `recreate()`.
  - Home shows `Notices.error(R.string.error_qa_login)` once when `lastQaError != null` ("Não deu pra entrar na conta de teste: tente de novo."), then clears it.

- [ ] **Step 4: Run them** → PASS. Then the test command → `BUILD SUCCESSFUL`.

- [ ] **Step 5: Phone smoke (operator's phone only, `[R-APK]`)**
Run: `adb -s <phone> install -r androidApp/build/outputs/apk/dev/debug/androidApp-dev-debug.apk` then `adb -s <phone> shell am start -n com.kal9941.forca.dev/com.kal9941.forca.MainActivity --es qa_guest true` → Home "Jogando como convidado"; with `--es qa_email <QA email> --es qa_password <QA password>` (values from the suite's `env.local.json`, never echoed) → Home shows the QA profile; `adb logcat -s Forca` shows `qaLogin -> 200` and no credential.

- [ ] **Step 6: Docs + test request**
  - `PROJECT_CONTEXT.md` §9 or §10.4: the three extras and the `dev` gate; `ROADMAP.md` §1 (plan 1 started, `F-004`..`F-007` open).
  - Ask the operator to commit; then open `T-003` in the suite's §6: what changed = QA extras (`qa_email`/`qa_password`, `qa_guest=true`, `dev` only, relaunch-safe); validate = launch with QA extras → Home shows the QA profile after `qa_reset_player(99)` ("Nível 1 · 99 pts") and the next game is `BALÃO`; `qa_guest=true` → fresh guest, R1 guest scenarios still green; unblocks the `Q-001` scenarios (win breakdown, level up, accented reveal). Then `scripts/publish-apk.sh T-003`.

---

### Task 2: `AccountSession` — Google link, D-34 switch, sign-out (shared)

**Files:**
- Create: `shared/.../auth/AccountSession.kt`, `shared/.../auth/GoogleIdTokenSource.kt`
- Modify: `shared/.../auth/AuthGateway.kt` (+ Supabase impl), `shared/.../profile/Profile.kt`, `shared/.../home/AppSources.kt`, `shared/.../home/HomeLoader.kt`, `shared/.../points/PointsLoader.kt`
- Test: `shared/src/commonTest/.../auth/AccountSessionTest.kt`, `HomeLoaderTest.kt`, `ProfileRepositoryTest.kt`

**Interfaces:**
- Consumes: Task 1 `AuthGateway.signOut()`, `GuestSession.ensure()`.
- Produces:
  - `data class GoogleToken(val idToken: String, val rawNonce: String?)`; `interface GoogleIdTokenSource { suspend fun request(): GoogleToken? }` (null = user cancelled; throws `NoGoogleAccount`).
  - `object IdentityInUse : Exception()`, `object NoGoogleAccount : Exception()`.
  - `AuthGateway.isGuest(): Boolean`, `AuthGateway.linkGoogle(token: GoogleToken)`, `AuthGateway.signInWithGoogle(token: GoogleToken)`.
  - `sealed interface GoogleOutcome { Linked; Switched; Cancelled; NoAccount; data class NeedsConfirm(val guestPoints: Int); data class Failed(val error: AppError) }`.
  - `class AccountSession(gateway: AuthGateway, session: GuestSession, profile: suspend () -> Profile)` with `suspend fun startGoogle(source: GoogleIdTokenSource): GoogleOutcome`, `suspend fun confirmSwitch(source: GoogleIdTokenSource): GoogleOutcome`, `suspend fun signOut(): AppError?` (null = done).
  - `Profile.hasOpenGame: Boolean` (`@SerialName("has_open_game")`, default `false` until `F-004` is delivered — cite `F-004` in the comment).
  - `HomeState.Ready(progress, isGuest: Boolean)`, same flag on the Points ready state; `AppSources.isGuest(): Boolean`.

- [ ] **Step 1: Write the failing tests** (`FakeGateway` gains `linkThrows`, `googleThrows`, `signOutThrows`, `guest`; a `FakeTokenSource` returns a queue of tokens/null/throws)

```kotlin
@Test fun linkSucceeds()                           // startGoogle → Linked; gateway.links == 1
@Test fun cancelledPickerChangesNothing()          // source returns null → Cancelled; links == 0
@Test fun noGoogleAccountOnDevice()                // source throws NoGoogleAccount → NoAccount
@Test fun identityInUseWithPointsAsksToConfirm()   // linkThrows IdentityInUse, profile 140 pts → NeedsConfirm(140); googleSignIns == 0
@Test fun openGameWithZeroPointsAsksToConfirm()    // 0 pts, hasOpenGame = true → NeedsConfirm(0)
@Test fun identityInUseWithoutProgressSwitches()   // 0 pts, no open game → Switched; googleSignIns == 1
@Test fun confirmSwitchRequestsFreshToken()        // after NeedsConfirm, confirmSwitch → source.requests == 2; signed in with the 2nd token
@Test fun otherLinkErrorFails()                    // linkThrows Unknown → Failed(AppError.Unknown)
@Test fun signOutCreatesFreshGuest()               // signOut() == null; gateway.signOuts == 1; signIns == 1 (via GuestSession.ensure)
@Test fun signOutOfflineKeepsAccount()             // signOutThrows Offline → signOut() == AppError.Offline; signIns == 0
// HomeLoaderTest
@Test fun readyCarriesGuestFlag()                  // sources.isGuest = false → Ready(…, isGuest = false)
// ProfileRepositoryTest
@Test fun readsHasOpenGameWhenPresent()            // JSON with "has_open_game": true → hasOpenGame; absent → false
```

- [ ] **Step 2: Run them** → FAIL (unresolved symbols).

- [ ] **Step 3: Implement**
  - `SupabaseAuthGateway.isGuest()` = current user's `isAnonymous` (no session → true); `linkGoogle` → `client.auth.linkIdentityWithIdToken(Google, token.idToken)` (pass `rawNonce` if the 3.9 signature accepts one) in `timed("auth", "linkGoogle")`; `signInWithGoogle` → `signInWith(IDToken) { idToken; provider = Google; nonce = rawNonce }` in `timed("auth", "signInGoogle")`; both rethrow an auth error whose code is `identity_already_exists` as `IdentityInUse` (read the code from the supabase-kt auth exception, never the message).
  - `AccountSession.startGoogle`: token (null → `Cancelled`; `NoGoogleAccount` → `NoAccount`) → `linkGoogle` → `Linked`; `IdentityInUse` → read `profile()`: progress = `totalPoints > 0 || hasOpenGame` → `NeedsConfirm(totalPoints)`, else `confirmSwitch`; other errors → `Failed(classify(t))`.
  - `confirmSwitch`: always requests a new token, then `signInWithGoogle` → `Switched`.
  - `signOut`: `gateway.signOut()` (Offline → return the error, nothing else changes); then `session.request(QaCommand.Guest)`-equivalent reset (add `GuestSession.resetToGuest()` that signs in anonymously on the next `ensure()`), `ensure()`, return null.
  - `HomeLoader`/`PointsLoader`: include `isGuest()` in the same `withSession` block.

- [ ] **Step 4: Run them** → PASS; then the test command → `BUILD SUCCESSFUL`.

---

### Task 3: Google sign-in and account UI (Android)

**Prerequisite (operator):** Google Cloud OAuth Web client + Android client (`com.kal9941.forca.dev`, debug SHA-1), Google provider on Supabase `dev`, `forca.dev.googleWebClientId` in `secrets.properties`, and `F-004` delivered (`B-NNN` from the db). Until then this task stays blocked; Tasks 1–2 do not depend on it.

**Gate (final review of Tasks 1–2):** first step of this task is adding `has_open_game` to `ProfileRepository`'s select (delivered by `F-004`) with its MockEngine test; without it a guest with 0 pts and an open game would switch without the D-34 warning. Also clear `AppContainer.lastResult` on every account change (spec §6.1).

**Files:**
- Create: `androidApp/.../auth/CredentialManagerTokenSource.kt`, `androidApp/.../ui/components/DangerButton.kt` (or in `Standards.kt`), `androidApp/.../ui/screens/home/AccountInUseDialog.kt`, `androidApp/.../ui/screens/points/LogoutDialog.kt`
- Modify: `gradle/libs.versions.toml`, `androidApp/build.gradle.kts`, `AppContainer.kt`, `ui/components/Standards.kt` (`StandardDialog`), `ui/screens/home/HomeScreen.kt` + `HomeViewModel.kt`, `ui/screens/points/PointsScreen.kt` + `PointsViewModel.kt`, `strings.xml`, `docs/USER_MESSAGES.md`, `.agents/AGENTS.md` §13, `.agents/PROJECT_CONTEXT.md` §2/§10, `SelectorInventoryTest.kt` (`screens` += `account`, `logout`)

**Interfaces:**
- Consumes: Task 2 `AccountSession`, `GoogleIdTokenSource`, `GoogleOutcome`, `HomeState.Ready.isGuest`.
- Produces: `StandardDialog(…, confirmDanger: Boolean = false)` that stacks its buttons (confirm on top, full width) when either label is longer than 12 characters (`[R-UISTD]` `DialogActions` rule); `DangerButton(text, onClick, tag, modifier)` (outline, brand red text, `Buttons.height`).

- [ ] **Step 1: Dependencies and config** — catalog entries `androidx.credentials:credentials`, `androidx.credentials:credentials-play-services-auth`, `com.google.android.libraries.identity.googleid:googleid` (newest stable compatible, recorded in `PROJECT_CONTEXT.md` §2); `BuildConfig.GOOGLE_WEB_CLIENT_ID` from `forca.<flavor>.googleWebClientId` through the existing `supabaseProperty`-style lookup (missing → that flavor fails with a clear message, spec §9).

- [ ] **Step 2: `CredentialManagerTokenSource(activity: ComponentActivity, webClientId: String) : GoogleIdTokenSource`** — `GetSignInWithGoogleOption.Builder(webClientId).setNonce(sha256(rawNonce))`; `GetCredentialCancellationException` → null; `NoCredentialException` → throw `NoGoogleAccount`; result `GoogleIdTokenCredential.createFrom(credential.data).idToken` → `GoogleToken(idToken, rawNonce)`. Created in the composable from `LocalActivity`/`LocalContext`, never stored in `AppContainer`.

- [ ] **Step 3: Home (artboards 11, 13, 14)** — when `isGuest`: `home_button_google` "Entrar com Google" (secondary button with the Google "G" mark from a vector resource) and `home_text_guest`; when signed: no Google button, `home_text_account` "Jogando com sua conta Google" *(placeholder until plan 2 shows the nickname)*. Outcomes: `Linked` → `Notices.success("Conta conectada.")` + reload; `Switched` → same; `Cancelled` → nothing; `NoAccount` → `Notices.info("Nenhuma conta Google neste aparelho.")`; `NeedsConfirm(n)` → `AccountInUseDialog` (`tagPrefix = "account"`, copy from Global Constraints, `confirmDanger = true`) → confirm calls `confirmSwitch`; `Failed(Offline)` → offline notice; `Failed(other)` → `Notices.error("Não deu pra entrar com Google: tente de novo.")`. The button shows `LoadingButton` while a request is in flight and ignores taps then.

- [ ] **Step 4: Points (artboards 20, 21)** — when signed: `points_card_account` (`StandardCard`: initial badge, `points_text_account_name` "Conta Google", `points_text_account_state` "Conta Google conectada") and, at the bottom, `DangerButton` `points_button_logout` "Sair da conta" → `LogoutDialog` (`tagPrefix = "logout"`, copy from Global Constraints, `confirmDanger = true`) → `signOut()`: `null` → navigate Home (`popUpTo<HomeRoute> { inclusive = true }`) + `Notices.success("Você saiu da conta.")`; `Offline` → offline notice, stay.

- [ ] **Step 5: Inventory and docs** — every new tag in `PROJECT_CONTEXT.md` §10.1/§10.2 + new §10.8 "Account and logout dialogs" and §10.0 counts; `SelectorInventoryTest` green; `AGENTS.md` §13 rows for `DangerButton` and stacked `StandardDialog`; `docs/USER_MESSAGES.md` rows for the four new texts.

- [ ] **Step 6: Whole suite** → `BUILD SUCCESSFUL`. **Phone check (operator, by hand — the Google picker is not automated):** link a guest with points → "Conta conectada.", points kept; sign out → fresh guest (Nível 1, 0 pts); sign in again with the same Google account from that guest after one game → D-34 dialog with the guest's points → "Entrar e descartar" → the Google account's points return.

- [ ] **Step 7: Test request** — ask the operator to commit; open `T-004`: what changed = account card, sign-out, D-34 dialog tags; validate with the QA account (Signed): Points shows `points_card_account` and `points_button_logout`; logout dialog "Ficar" keeps the account, "Sair" → Home as a fresh guest (`home_button_google` visible, `home_text_guest`); Google picker itself out of scope (validated by hand). Then `scripts/publish-apk.sh T-004`.
