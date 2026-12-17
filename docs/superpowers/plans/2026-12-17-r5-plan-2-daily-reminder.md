# R5 Plan 2 — Daily-word reminder Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A 9:00 local notification "Palavra do dia" for logged-in accounts that have not played today's word, with an on/off row in Settings.

**Architecture:** Decisions live in `shared` (`ReminderSettings`, `shouldNotify`, `GuestSession.isStoredAccount`); Android owns scheduling (WorkManager unique periodic work), the notification and the permission. The worker never creates a session or a game.

**Tech Stack:** Kotlin, WorkManager `androidx.work:work-runtime-ktx` 2.12.0 (fallback 2.11.2 if it does not build with AGP 9.5.3), Jetpack Compose, `java.time` (minSdk 26), JUnit 4.

**Spec:** `docs/superpowers/specs/2026-12-17-r5-improvements-design.md` part 2; mockups 32–34 (canvas page "R5 · melhorias", approved 2026-12-17).

## Global Constraints
- Copy (pt-BR, `strings.xml` only): section "NOTIFICAÇÕES" (`settings_section_notify`), row "Avisar da palavra do dia" (`settings_notify`), hint on "Todo dia às 9h, se você ainda não jogou" / off "Desligado" (`settings_notify_hint_on`/`_off`), channel name "Palavra do dia" (`notify_channel_daily`), notification title "Palavra do dia" (`notify_daily_title`), text "A palavra do dia já está esperando por você." (`notify_daily_text`). Also listed in `docs/USER_MESSAGES.md`.
- Tags (`[R-SELECTOR]`, `PROJECT_CONTEXT.md` §10.9 in the same commit): `settings_text_section_notify`, `settings_row_notify` (row carries `checked`, like `settings_row_dark`), `settings_text_notify`, `settings_switch_notify`.
- Version `0.6.0.1`, versionCode 9 (`[R-VERSION]`), `CHANGELOG.md` entry; gates `[R-GATES]`: `./gradlew :shared:allTests :androidApp:testDevDebugUnitTest lint :androidApp:assembleDevDebug` (Windows `gradlew.bat`).
- Logs (`ForcaLog.event`): `reminder scheduled <delay>` · `reminder cancelled <reason>` · `reminder shown` · `reminder skipped <reason>` · `reminder permission granted|denied`; never the email or the word.
- No exact alarm permission, no FCM. `qa_notify` extra only when `BuildConfig.QA_LOGIN_ENABLED`.
- Commit only with the operator's approval (`[R-COMMITOK]`); hand-off `T-016` + APK in the same turn the change is green (`[R-SUITEHANDOFF]`), after `[R-SUITECHECK]`.

## Review Focus
- Signed out (or the session expired) between two runs: the worker must not notify a guest → `DailyReminderTest.guestNeverNotified` + worker uses `isStoredAccount()`.
- Offline at 9:00: notify anyway → `DailyReminderTest.statusFailureNotifies`.
- Permission revoked in system settings while the work is scheduled: the worker must not crash → worker checks `NotificationManagerCompat.areNotificationsEnabled()` and logs `reminder skipped no_permission`.
- Opening the app at 8:59 and at 9:00 must aim at today 9:00 and tomorrow 9:00 respectively → `ReminderTimeTest`.
- Turning the row on after a permanent denial must not loop the system prompt → Task 4 opens the app's notification settings instead; covered by `NotifyRowStateTest`.

---

### Task 1: Reminder decisions in `shared`

**Files:**
- Create: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/reminder/DailyReminder.kt`
- Modify: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/auth/GuestSession.kt`
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/reminder/DailyReminderTest.kt`, `.../auth/GuestSessionTest.kt` (existing file: add cases)

**Interfaces:**
- Produces: `class ReminderSettings(store: SettingsStore)` with `val enabled: StateFlow<Boolean>` (key `daily_reminder`, default `true`), `fun setEnabled(on: Boolean)`, `fun markDailyFinished()` (sets `daily_reminder_ask_pending` only if `daily_reminder_asked` is false), `fun takePermissionAsk(): Boolean` (true once: clears pending, sets asked); `fun shouldNotify(isAccount: Boolean, status: Result<DailyCardState>): Boolean`; `suspend fun GuestSession.isStoredAccount(): Boolean`.

- [ ] **Step 1: Write the failing tests** — `DailyReminderTest`: `guestNeverNotified` (`shouldNotify(false, success(Available()))` false), `availableNotifies`, `inProgressNotifies`, `doneSkips`, `unavailableSkips`, `statusFailureNotifies` (`failure(AppError.Offline)` → true), `enabledDefaultsTrueAndPersists` (fake `SettingsStore`), `permissionAskIsOfferedOnce` (`markDailyFinished(); takePermissionAsk()` true, second `takePermissionAsk()` false, `markDailyFinished()` again → still false). `GuestSessionTest`: `isStoredAccountNeverSignsInAnonymously` (no stored session → false and the fake gateway's anonymous sign-in count stays 0), `isStoredAccountTrueForRestoredNonAnonymous`.
- [ ] **Step 2:** Run `./gradlew :shared:allTests` → the new tests fail (unresolved references).
- [ ] **Step 3:** Implement `DailyReminder.kt` (same store pattern as `ThemeSettings`) and `isStoredAccount()`: under the mutex, `gateway.awaitRestored()` (any exception → fall back to the locally stored user) then `!gateway.isGuest()`; it never calls `signInAnonymously`.
- [ ] **Step 4:** Run `./gradlew :shared:allTests` → all pass.

### Task 2: Next 9:00

**Files:**
- Create: `androidApp/src/main/kotlin/com/kal9941/forca/reminder/ReminderTime.kt`
- Test: `androidApp/src/test/kotlin/com/kal9941/forca/ReminderTimeTest.kt`

**Interfaces:**
- Produces: `fun delayUntilNext(now: ZonedDateTime, hour: Int = 9): java.time.Duration`.

- [ ] **Step 1:** Tests: 08:59:30 → 30 s; 09:00:00 → 24 h; 21:15 → 11 h 45 min; 23:59 on Dec 31 → 9 h 1 min (year rollover).
- [ ] **Step 2:** Run `./gradlew :androidApp:testDevDebugUnitTest --tests '*ReminderTimeTest'` → fail.
- [ ] **Step 3:** Implement with `now.toLocalDate().atTime(hour, 0).atZone(now.zone)`, plus one day when not after `now`.
- [ ] **Step 4:** Same command → pass.

### Task 3: Worker, scheduler, notification, QA trigger

**Files:**
- Modify: `gradle/libs.versions.toml`, `androidApp/build.gradle.kts` (WorkManager), `androidApp/src/main/AndroidManifest.xml` (`android.permission.POST_NOTIFICATIONS`)
- Create: `androidApp/src/main/kotlin/com/kal9941/forca/reminder/DailyReminderWorker.kt`, `.../reminder/ReminderScheduler.kt`
- Modify: `AppContainer.kt` (`val reminder = ReminderSettings(store)`, `val reminderScheduler`), `ForcaApp.kt`, `MainActivity.kt`, `shared/.../auth/QaCommand.kt` (`QA_EXTRA_NOTIFY = "qa_notify"`), `strings.xml`
- Test: `androidApp/src/test/kotlin/com/kal9941/forca/QaNotifyExtraTest.kt`

**Interfaces:**
- Consumes: Task 1 `ReminderSettings`, `shouldNotify`, `isStoredAccount`; Task 2 `delayUntilNext`.
- Produces: `class ReminderScheduler(context: Context)` with `fun sync(shouldRun: Boolean)` (true → `enqueueUniquePeriodicWork("daily_reminder", KEEP, 24 h, initialDelay = delayUntilNext(now))`; false → `cancelUniqueWork`) and `fun runNow()` (one-time request with input `force=true`); `fun parseQaNotify(extras: Map<String, String?>, enabled: Boolean): Boolean`.

- [ ] **Step 1:** `QaNotifyExtraTest`: `qa_notify=true` with QA enabled → true; QA disabled (`prod`) → false; absent → false.
- [ ] **Step 2:** Run it → fail; add `parseQaNotify` next to `parseQaCommand` → pass.
- [ ] **Step 3:** Worker `doWork`: `!reminder.enabled.value` → skip `disabled`; `!areNotificationsEnabled()` → skip `no_permission`; `isStoredAccount()` false → skip `guest` and `scheduler.sync(false)`; else `shouldNotify(true, runCatching { daily.status().toCardState() })` → post the notification (channel created once, id 1001, auto-cancel, tap = `PendingIntent` to `MainActivity`, `FLAG_IMMUTABLE`) and log `reminder shown`, or skip `played`. Always `Result.success()`.
- [ ] **Step 4:** Wiring: `ForcaApp.onCreate` launches (application scope, IO) `scheduler.sync(reminder.enabled.value && session.isStoredAccount() && notificationsAllowed)`; the sign-out success path calls `sync(false)`; a Google link/switch success calls the same sync as app start. `MainActivity` handles `qa_notify` (onCreate and `onNewIntent`, without restarting the task) → `scheduler.runNow()`.
- [ ] **Step 5:** Run `./gradlew :androidApp:assembleDevDebug` → BUILD SUCCESSFUL.

### Task 4: Settings row

**Files:**
- Modify: `ui/screens/settings/SettingsScreen.kt`, `SettingsViewModel.kt`, `navigation/ForcaNavHost.kt`, `strings.xml`, `docs/USER_MESSAGES.md`, `.agents/PROJECT_CONTEXT.md` §10.9 (+ §10.0 count 19 → 23)
- Test: `androidApp/src/test/kotlin/com/kal9941/forca/NotifyRowStateTest.kt`

**Interfaces:**
- Produces: `fun notifyRowChecked(enabled: Boolean, permitted: Boolean): Boolean` and `enum class NotifyTap { Toggle, RequestPermission, OpenSystemSettings }` with `fun notifyTap(turningOn: Boolean, permitted: Boolean, asked: Boolean, rationale: Boolean): NotifyTap`.

- [ ] **Step 1:** `NotifyRowStateTest`: checked only when enabled and permitted; turning off → `Toggle`; turning on with permission → `Toggle`; on without permission, never asked → `RequestPermission`; on without permission, asked and no rationale (permanent denial) → `OpenSystemSettings`; asked with rationale → `RequestPermission`.
- [ ] **Step 2:** Run → fail; implement in `SettingsScreen.kt` (file-level functions) → pass.
- [ ] **Step 3:** UI: section "NOTIFICAÇÕES" between Aparência and Conta, **only for non-guest accounts**; the dark-mode row's layout extracted into one private `SwitchRow(title, hint, checked, rowTag, textTag, switchTag, onChange)` used by both rows (bell icon only on the new row is not needed: mockup icons are decorative, keep rows text-only like today); permission via `rememberLauncherForActivityResult(RequestPermission())` on API 33+; `OpenSystemSettings` → `Settings.ACTION_APP_NOTIFICATION_SETTINGS`; on return (`ON_RESUME`) re-read permission; every change ends in `reminderScheduler.sync(...)`.
- [ ] **Step 4:** Run `./gradlew :androidApp:testDevDebugUnitTest` → pass (including `SelectorInventoryTest` with the new §10.9 rows).

### Task 5: Permission asked after the first daily

**Files:**
- Modify: `ui/screens/result/DailyResultViewModel.kt` (call `container.reminder.markDailyFinished()` once the finished daily is shown), `ui/screens/home/HomeScreen.kt` (on API 33+, permission not granted and `takePermissionAsk()` true → launch the system prompt; granted → log + `sync`, denied → log; nothing on API < 33)

- [ ] **Step 1:** Covered by Task 1's `permissionAskIsOfferedOnce`; run `./gradlew :shared:allTests :androidApp:testDevDebugUnitTest` → pass.

### Task 6: Release, gates, hand-off

**Files:**
- Modify: `version.properties` (0.6.0.1 / 9), `CHANGELOG.md`, `.agents/PROJECT_CONTEXT.md` §1 (test count), `.agents/ROADMAP.md` §1, `README.md` (test count), `.agents/LOGS.md`; append `T-016` to `../appium-jogo-forca/.agents/ROADMAP.md` §6

- [ ] **Step 1:** Run the gates → all green; recount `@Test` (`grep -rn "@Test\b"` in both test source sets) and update the three places.
- [ ] **Step 2:** `[R-SUITECHECK]`, then install on the operator's phone (`adb -s <serial> install -r`) and check: Settings row (logged account), `adb shell am start … --es qa_notify true` shows the notification; with today's daily done, it does not.
- [ ] **Step 3:** Append `T-016` (what changed with tags and copy; impact: grep suite `tests/features`/`tests/steps` for `settings_` — Settings gains a section above Conta, so steps that tap Conta rows by position or expect the account section right after Aparência may need `scrollUntilVisible`; new scenarios: row hidden for guests, toggle persists across relaunch, `qa_notify=true` shows "Palavra do dia" in the shade for an account with the daily not played and nothing after the daily is done; the permission dialog appears once after the first daily on Android 13+). Publish with `bash scripts/publish-apk.sh T-016` after the commit is approved (or `--allow-dirty` per `[R-APK]`).
- [ ] **Step 4:** Ask the operator to approve the commit (message `feat(reminder): daily-word reminder at 9:00 with a Settings toggle (R5-02)`).
