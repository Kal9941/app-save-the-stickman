# R5 Part 3 — Email + Password Login Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A guest can create an email + password account (same user, progress kept, confirmed by a 6-digit code), sign in to an existing email account (D-34 warning first), and reset a forgotten password with a code. This is `R5-03` / D-42.

**Architecture:**
- **`shared`:** a new `EmailAccount` (next to `AccountSession`) owns the flow and its outcomes. Pure helpers own validation and error mapping. `AuthGateway` gains six Supabase Auth calls.
- **`androidApp`:** one new route, `EmailRoute`, with `EmailScreen` + `EmailViewModel` (tabs Criar conta · Entrar, code step, reset step). New entry points are the login dialog and the guest block in Settings. Settings shows an email account as "Conta com email".
- **No db change:** converting an anonymous user keeps its id, and `private.is_anonymous` reads `auth.users.is_anonymous`, which Supabase clears once the email is verified.

**Tech Stack:** Kotlin Multiplatform (`shared`), Compose (`androidApp`), supabase-kt 3.9.0 `auth-kt` (`updateUser`, `verifyEmailOtp`, `resendEmail`, `resetPasswordForEmail`, `signInWith(Email)`), kotlin.test / JUnit 4.

**Spec:** `docs/superpowers/specs/2026-12-17-r5-improvements-design.md` part 3.
- Mockups 35–40 approved 2026-12-17: canvas page "R5 · melhorias", second row.
- Operator ruling 2026-12-17: if the app dies between the code and the password, the player recovers through "Esqueci a senha". No extra screen.

## Global Constraints
- Never on a branch: work on `master` (D-28). Commit only with the operator's approval, by path.
- User-facing copy only in `strings.xml`, pt-BR, catalogued in `docs/USER_MESSAGES.md`. Errors follow "Não deu pra <ação>: <motivo>." (`[R-UISTD]`).
- Business logic in `shared`; `androidApp` only wires UI. Never swallow `CancellationException` (`classify` rethrows it).
- Logs: `ForcaLog.event("email", <op>, <outcome>)`. **Never the email, the password or the code.**
- Password minimum **8** characters (spec). Code: **6** digits. "Reenviar código" after **60 s**.
- Every new `testTag` goes in `.agents/PROJECT_CONTEXT.md` §10 (`SelectorInventoryTest` fails otherwise). Any new standard component goes in `AGENTS.md` §13 `[R-UISTD]`.
- Version **0.7.0.1**, versionCode **11**, with a `CHANGELOG.md` entry. Suite `T-NNN` + APK via `scripts/publish-apk.sh` in the same turn the change is green.
- **Operator prerequisite** (blocks phone validation only, not the code), on Supabase `dev`:
  - custom SMTP;
  - templates "Change email address" and "Reset password" showing `{{ .Token }}`;
  - email confirmations on;
  - minimum password length 8.

## Review Focus
1. **App killed after the code, before the password:** the account has the email and no password. "Entrar" answers `invalid_credentials`, and "Esqueci a senha" must work for it (ruling). → Task 1 test `passwordFailureAfterCodeStillCreatesTheAccount`, plus the T-NNN item.
2. **Email that belongs to a Google account, or to another email account, on Criar conta:** `email_exists` / `user_already_exists` must become "Esse email já tem conta. Use a aba Entrar.", never a generic error. → Task 1 `emailErrorOf` tests.
3. **Codes typed with spaces, or pasted with a dash:** the code field keeps digits only, at most 6. A wrong or expired code shows the field error and keeps the typed email. → Task 1 `codeDigits` tests.
4. **Signing in while the guest has points or an open game:** the D-34 dialog comes first, before any network sign-in. Cancelling keeps the guest untouched. Same before sending a reset code. → Task 1 `signInWithGuestProgressAsksFirst` / `resetWithGuestProgressAsksFirst`.
5. **Rate limit or offline at any step:** a notice, the screen stays, the typed fields stay. Never a crash or a jump back to Home. → Task 1 mapping tests, plus Task 3 ViewModel state tests.

---

### Task 1: Shared email flow (`EmailAccount`, validation, error mapping, gateway)

**Files:**
- Create: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/auth/EmailAccount.kt`
- Modify: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/auth/AuthGateway.kt` (interface + `SupabaseAuthGateway`)
- Modify: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/auth/AccountInfo.kt` (provider)
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/auth/EmailAccountTest.kt`, `AccountInfoTest.kt` (existing file if present, else new)

**Interfaces:**
- Produces:
  - `const val MIN_PASSWORD = 8`, `const val CODE_LENGTH = 6`, `const val RESEND_SECONDS = 60`.
  - `enum class EmailError { InvalidEmail, WeakPassword, EmailTaken, WrongCredentials, EmailNotConfirmed, WrongCode, RateLimited, Offline, Generic }`
  - `fun emailErrorOf(e: AppError): EmailError`
  - `fun validateEmail(email: String): EmailError?` (trimmed; one `@`, a `.` after it, no spaces → else `InvalidEmail`)
  - `fun validatePassword(password: String): EmailError?` (`length < MIN_PASSWORD` → `WeakPassword`)
  - `fun codeDigits(input: String): String` (digits only, first 6)
  - `sealed interface EmailOutcome { data class CodeSent(val email: String); data object AccountCreated; data object SignedIn; data class NeedsConfirm(val guestPoints: Int); data class Failed(val error: EmailError) }`
  - `class EmailAccount(gateway: AuthGateway, session: GuestSession, profile: suspend () -> Profile)` with:
    - `suspend fun create(email: String, password: String): EmailOutcome`
    - `suspend fun confirmCode(email: String, code: String, password: String): EmailOutcome`
    - `suspend fun resendCode(email: String): EmailOutcome`
    - `suspend fun signIn(email: String, password: String, confirmed: Boolean): EmailOutcome`
    - `suspend fun startReset(email: String, confirmed: Boolean): EmailOutcome`
    - `suspend fun finishReset(email: String, code: String, newPassword: String): EmailOutcome`
  - `AuthGateway` additions, each with a default that throws `AppError.Unknown("unsupported")` so the existing fakes still compile:
    - `requestEmailLink(email)` → `updateUser { this.email = email }`
    - `verifyEmailChange(email, code)` → `verifyEmailOtp(OtpType.Email.EMAIL_CHANGE, email, code)`
    - `resendEmailChange(email)` → `resendEmail(OtpType.Email.EMAIL_CHANGE, email)`
    - `setPassword(password)` → `updateUser { this.password = password }`
    - `sendPasswordReset(email)` → `resetPasswordForEmail(email)`
    - `verifyRecovery(email, code)` → `verifyEmailOtp(OtpType.Email.RECOVERY, email, code)`
  - `AccountInfo` gains `val isEmail: Boolean = false`, true when the user's identities contain `email` and not `google`. `accountInfoOf(metadata, email, providers: List<String> = emptyList())`; the gateway passes `user.identities?.map { it.provider }`.
- Consumes: `GuestSession.switchTo {}` (already used by `AccountSession`), `Profile.totalPoints` / `hasOpenGame`, `classify`.

Mapping (`AppError` → `EmailError`):

| `AppError` | `EmailError` |
|---|---|
| `Offline` | `Offline` |
| `Contract`: `email_address_invalid`, `validation_failed` | `InvalidEmail` |
| `Contract`: `weak_password` | `WeakPassword` |
| `Contract`: `email_exists`, `user_already_exists`, `identity_already_exists` | `EmailTaken` |
| `Contract`: `invalid_credentials` | `WrongCredentials` |
| `Contract`: `email_not_confirmed` | `EmailNotConfirmed` |
| `Contract`: `otp_expired` | `WrongCode` |
| `Contract`: `over_email_send_rate_limit`, `over_request_rate_limit` | `RateLimited` |
| anything else | `Generic` |

Flow rules:
- `create`: local validation first, with no network. Then `requestEmailLink` → `CodeSent(email.trim())`.
- `confirmCode`:
  - `codeDigits(code).length != 6` → `Failed(WrongCode)`, with no network.
  - Otherwise `verifyEmailChange`, then `setPassword`.
  - If `setPassword` fails after the verify succeeded, still return `AccountCreated` and log `password_set_failed` (ruling: recover by reset).
- `signIn` / `startReset` with `confirmed = false`: when the guest has `totalPoints > 0 || hasOpenGame` → `NeedsConfirm(points)`. Neither `signInWithEmail` nor `sendPasswordReset` is called before the confirmation.
- `signIn`: `session.switchTo { gateway.signInWithEmail(...) }` → `SignedIn`.
- `finishReset`: `session.switchTo { verifyRecovery(...); setPassword(...) }` → `SignedIn`. Validate the password and the code first.

- [ ] **Step 1: Write the failing tests** (`EmailAccountTest`, fake gateway recording calls, like `GuestSessionTest`'s `FakeGateway`)

```kotlin
@Test fun shortPasswordFailsWithoutNetwork()          // create("a@b.co","1234567") == Failed(WeakPassword); gateway calls == 0
@Test fun invalidEmailFailsWithoutNetwork()           // " a b@c" and "ab.c" → Failed(InvalidEmail)
@Test fun createSendsTheCodeToTheTrimmedEmail()       // create(" a@b.co ","12345678") == CodeSent("a@b.co"); requestEmailLink("a@b.co")
@Test fun takenEmailMapsToEmailTaken()                // requestEmailLink throws Contract("email_exists") → Failed(EmailTaken)
@Test fun confirmVerifiesThenSetsThePassword()        // order: verifyEmailChange, setPassword → AccountCreated
@Test fun passwordFailureAfterCodeStillCreatesTheAccount() // setPassword throws Offline → AccountCreated
@Test fun wrongCodeMapsToWrongCode()                  // verify throws Contract("otp_expired") → Failed(WrongCode); setPassword not called
@Test fun incompleteCodeFailsWithoutNetwork()         // "12 3" → Failed(WrongCode)
@Test fun signInWithGuestProgressAsksFirst()          // profile 140 pts, confirmed=false → NeedsConfirm(140); signInWithEmail not called
@Test fun signInConfirmedSwitchesTheSession()         // confirmed=true → SignedIn; signInWithEmail called once
@Test fun wrongPasswordMapsToWrongCredentials()       // Contract("invalid_credentials") → Failed(WrongCredentials)
@Test fun resetWithGuestProgressAsksFirst()           // startReset(..., false) with 140 pts → NeedsConfirm(140); sendPasswordReset not called
@Test fun finishResetVerifiesAndSetsThePassword()     // → SignedIn; order verifyRecovery, setPassword
@Test fun rateLimitAndOfflineAreKept()                // over_email_send_rate_limit → RateLimited; AppError.Offline → Offline
@Test fun codeDigitsKeepsSixDigits()                  // codeDigits("12-34 567") == "123456"; codeDigits("ab") == ""
```
Plus in `AccountInfoTest`: `emailIdentityIsAnEmailAccount` (`["email"]` → `isEmail = true`) and `googleWinsOverEmail` (`["email","google"]` → false).

- [ ] **Step 2: Run, expect RED.** `./gradlew :shared:allTests` → FAIL with unresolved `EmailAccount`, `emailErrorOf` and the others.
- [ ] **Step 3: Implement** the interfaces above. `attempt(op)` wraps each public call like `AccountSession.attempt`: catch → `Failed(emailErrorOf(classify(t)))`, then log `ForcaLog.event("email", op, outcomeName)`.
- [ ] **Step 4: Run, expect GREEN.** `./gradlew :shared:allTests` → all pass.

### Task 2: Standard components — secret/code text input and the dialog's extra button

**Files:**
- Modify: `androidApp/src/main/kotlin/com/kal9941/forca/ui/components/Standards.kt` (`TextInput`, `StandardDialog`)
- Create: `androidApp/src/main/kotlin/com/kal9941/forca/ui/components/CodeInput.kt`
- Modify: `.agents/AGENTS.md` §13 `[R-UISTD]` (CodeInput row; `TextInput` secret variant; dialog extra action)
- Test: `androidApp/src/test/kotlin/com/kal9941/forca/CodeInputTest.kt`

**Interfaces:**
- Produces:
  - `TextInput(..., keyboardType: KeyboardType = KeyboardType.Ascii, secret: Boolean = false, messagePrefix: String = tag.substringBefore('_'))`.
    - `secret` adds `PasswordVisualTransformation` and a trailing 48 dp eye button tagged `${tag}_toggle`, with the content description "Mostrar senha" / "Ocultar senha".
    - The error and support tags become `${messagePrefix}_text_error` / `${messagePrefix}_text_support`. The default keeps today's tags.
  - `CodeInput(value: String, onValueChange: (String) -> Unit, tag: String, error: String?, enabled: Boolean, onDone: () -> Unit)`.
    - Six boxes, as in mockup 37, built from `BasicTextField` + `decorationBox`, numeric keyboard.
    - Input passes through `codeDigits` from Task 1.
    - Error tag `${tag}_error`.
  - `fun codeBoxes(value: String): List<Char?>` (6 entries) for the boxes. Unit-tested.
  - `StandardDialog(..., extraSlot: (@Composable (Modifier) -> Unit)? = null)`, rendered between the confirm and cancel actions.

- [ ] **Step 1: Failing test.** `codeBoxes("48")` returns `['4','8',null,null,null,null]`, and `codeBoxes("1234567")` keeps 6.
- [ ] **Step 2: RED.** `./gradlew :androidApp:testDevDebugUnitTest --tests '*CodeInputTest'` → unresolved `codeBoxes`.
- [ ] **Step 3: Implement.** Existing callers of `TextInput` / `StandardDialog` compile unchanged (defaults).
- [ ] **Step 4: GREEN**, plus `:androidApp:assembleDevDebug`.

### Task 3: Email route — screen, ViewModel, entry points

**Files:**
- Create: `androidApp/src/main/kotlin/com/kal9941/forca/ui/screens/email/EmailScreen.kt`, `EmailViewModel.kt`
- Modify:
  - `navigation/ForcaNavHost.kt`: `@Serializable data class EmailRoute(val tab: String = "create")`; the composable; `AccountInUseDialog` gains a `body: String` parameter.
  - `ui/components/LoginDialog.kt`: `onEmail`, with the extra button tagged `login_button_email`.
  - `ui/screens/settings/SettingsScreen.kt`: guest block gets "Entrar com email" (`settings_button_email`); an email account renders without the switch-account chevron and is not clickable.
  - `ui/screens/settings/SettingsViewModel.kt`: `SettingsAccount.isEmail` from `AccountInfo.isEmail`.
  - `AppContainer.kt`: `val email = EmailAccount(auth, session) { profile.mine() }`, next to `val account = AccountSession(auth, session) { profile.mine() }`.
  - `res/values/strings.xml`.
- Test: `androidApp/src/test/kotlin/com/kal9941/forca/EmailStateTest.kt`

**Interfaces:**
- Consumes: Task 1 `EmailAccount` and `EmailOutcome`/`EmailError`; Task 2 `TextInput(secret, messagePrefix)`, `CodeInput`, `StandardDialog(extraSlot)`.
- Produces:
  - `enum class EmailTab { Create, SignIn }`.
  - `sealed interface EmailStep { data class Form(val tab: EmailTab); data class Code(val email: String); data class Reset(val email: String) }`.
  - `data class EmailUi(step, email, password, code, newPassword, fieldError: EmailError?, busy: Boolean, resendIn: Int, confirmPoints: Int?)`.
  - `fun reduce(ui: EmailUi, outcome: EmailOutcome): EmailUi`. It is pure and unit-tested, and decides which field shows an error and when the step changes:
    - `CodeSent` → `Code` (or stays in `Reset` after `startReset`), with `resendIn = RESEND_SECONDS`.
    - Field errors: `InvalidEmail` / `EmailTaken` under the email; `WeakPassword` / `WrongCredentials` under the password; `WrongCode` under the code.
    - `RateLimited` / `Offline` / `Generic` / `EmailNotConfirmed` → no field error; a one-shot event → notice.
    - `NeedsConfirm(p)` → `confirmPoints = p`.
  - Events: `Done(created: Boolean)` → `freshHome` plus the notice "Conta criada." (created) or `notice_account_linked` "Conta conectada." (signed in); `Notice(EmailError)`. Every `Done` calls `container.syncReminder()`, as the Google flow does.

Copy (keys → pt-BR):

| Key | Text |
|---|---|
| `login_email` / `settings_email` | Entrar com email |
| `login_body` | Com uma conta seu progresso fica salvo e você entra no ranking com um apelido. Seu nome nunca aparece. |
| `email_title` | Entrar com email |
| `email_tab_create` / `email_tab_signin` | Criar conta / Entrar |
| `email_field_address` / `email_field_password` / `email_field_new_password` / `email_field_code` | Email / Senha / Nova senha / Código |
| `email_password_support` | Mínimo de 8 caracteres |
| `email_create_info` | Vamos mandar um código de 6 dígitos para o seu email. Seu progresso de convidado continua nesta conta. |
| `email_button_create` / `email_button_signin` | Criar conta / Entrar |
| `email_forgot` | Esqueci a senha |
| `email_code_title` | Confira seu email |
| `email_code_info` | Mandamos um código de 6 dígitos para %1$s. Ele vale por 1 hora. |
| `email_button_confirm` | Confirmar |
| `email_resend_wait` | Reenviar código em %1$d:%2$02d |
| `email_resend` / `email_change` | Reenviar código / Trocar email |
| `email_spam` | Não chegou? Veja a caixa de spam. |
| `email_reset_title` | Nova senha |
| `email_reset_info` | Mandamos um código para %1$s. Digite o código e a nova senha. |
| `email_button_save` | Salvar e entrar |
| `email_signin_info` | Se este convidado tem pontos, avisamos antes de entrar: o progresso dele é descartado. |

Errors:

| Key | Text |
|---|---|
| `email_error_invalid` | Digite um email válido. |
| `email_error_weak` | A senha precisa ter pelo menos 8 caracteres. |
| `email_error_taken` | Esse email já tem conta. Use a aba Entrar. |
| `email_error_credentials` | Email ou senha incorretos. |
| `email_error_code` | Código errado ou vencido. |
| `email_error_not_confirmed` | Confirme seu email com o código que mandamos. |
| `notice_rate_limited` | Muitas tentativas. Tente de novo em alguns minutos. |
| `error_email` | Não deu pra entrar com email: tente de novo. |
| `notice_account_created` | Conta criada. |
| `settings_account_email` | Conta com email |
| `account_in_use_body_email` | Entrar nela descarta o progresso deste convidado (%1$d pts). O progresso da conta continua como está. |

Tags (inventory §10.13 Email + §10.9/§10.12 additions):
- `email_button_back`, `email_text_title`, `email_tab_create`, `email_tab_signin`.
- Fields: `email_field_address`, `email_field_password` (+ `_toggle`), `email_field_new_password` (+ `_toggle`), `email_field_code`.
- Messages: `email_address_text_error`, `email_password_text_error`, `email_password_text_support`, `email_code_error`.
- Buttons: `email_button_create`, `email_button_signin`, `email_button_forgot`, `email_button_confirm`, `email_button_resend`, `email_button_change`, `email_button_save`.
- Texts: `email_text_resend_wait`, `email_text_code_info`, `email_text_reset_info`, `email_loading`.
- Elsewhere: `login_button_email`, `settings_button_email`.

- [ ] **Step 1: Failing tests** (`EmailStateTest`, pure `reduce`):

```kotlin
@Test fun codeSentMovesToTheCodeStepWithTheResendTimer() // Form(Create) + CodeSent("a@b.co") → step Code("a@b.co"), resendIn 60
@Test fun takenEmailShowsUnderTheEmail()                 // Failed(EmailTaken) → fieldError EmailTaken, step unchanged, email kept
@Test fun wrongCodeKeepsTheCodeStep()                    // Code step + Failed(WrongCode) → still Code, fieldError WrongCode
@Test fun offlineAndRateLimitAreNoticesNotFieldErrors()  // fieldError null, step and fields unchanged
@Test fun needsConfirmOpensTheDialog()                   // NeedsConfirm(140) → confirmPoints 140
```
- [ ] **Step 2: RED.** `./gradlew :androidApp:testDevDebugUnitTest --tests '*EmailStateTest'`.
- [ ] **Step 3: Implement** `reduce`, the ViewModel and the screen, following mockups 36–39.
  - Back from the `Code` or `Reset` step returns to `Form`; back from `Form` pops the route.
  - The resend countdown is a ViewModel coroutine ticking each second.
  - The login dialog and Settings guest button navigate to `EmailRoute()`.
- [ ] **Step 4: Inventory + gates.** Add the tags to `PROJECT_CONTEXT.md` §10 (new §10.13 and the §10.0 index row) and the copy to `docs/USER_MESSAGES.md`. Run `./gradlew :shared:allTests :androidApp:testDevDebugUnitTest lint :androidApp:assembleDevDebug` → all green.

### Task 4: Release, validation and the suite

**Files:**
- Modify: `version.properties` (0.7.0.1 / 11), `CHANGELOG.md`, test counts (`PROJECT_CONTEXT.md` §1, `ROADMAP.md` §1, `README.md`), `.agents/ROADMAP.md` (R5-03 status), `.agents/LOGS.md`.
- Other repo (own block only): `../appium-jogo-forca/.agents/ROADMAP.md`, new `T-NNN`.

- [ ] **Step 1:** Final self-review plus one independent reviewer of the whole diff (Review Focus above).
- [ ] **Step 2:** Check the suite is idle, then install on the A25.
  - Needs the operator's SMTP setup. With it, on `dev`: create an account with a real inbox (code arrives; Home shows "Conta criada."; Settings shows "Conta com email"); sign out; sign in again; "Esqueci a senha" round trip.
  - Check `private.is_anonymous` turned false: `set_nickname` works for the new account.
  - Without SMTP: only the local paths (validation, tabs, guest D-34 dialog), stated in the T-NNN.
- [ ] **Step 3:** Open the `T-NNN` (what changed, the tag list, the impact on 4.x/8.x login and Settings steps, what to validate, the SMTP dependency). Publish the APK (`scripts/publish-apk.sh T-NNN`). Docs lint in both repos and `scripts/check-version.sh`.
- [ ] **Step 4:** Ask the operator to approve commit `feat(auth): email + password accounts with a 6-digit code (R5-03)` (includes this plan).
