package com.kal9941.forca

import android.content.Context
import com.kal9941.forca.auth.PrefsSettingsStore
import com.kal9941.forca.net.ConnectivityWatcher
import com.kal9941.forca.shared.auth.AccountSession
import com.kal9941.forca.shared.auth.EmailAccount
import com.kal9941.forca.shared.auth.GuestSession
import com.kal9941.forca.shared.auth.SupabaseAuthGateway
import com.kal9941.forca.shared.config.ConfigRepository
import com.kal9941.forca.shared.config.VersionGate
import com.kal9941.forca.shared.core.createSupabase
import com.kal9941.forca.shared.daily.DailyRepository
import com.kal9941.forca.shared.game.GameRepository
import com.kal9941.forca.shared.game.GameState
import com.kal9941.forca.shared.practice.PracticeDeck
import com.kal9941.forca.shared.practice.parsePracticePack
import com.kal9941.forca.shared.profile.NicknameEditor
import com.kal9941.forca.shared.profile.ProfileRepository
import com.kal9941.forca.shared.ranking.RankingRepository
import com.kal9941.forca.shared.settings.ThemeSettings
import com.kal9941.forca.reminder.ReminderScheduler
import com.kal9941.forca.shared.reminder.ReminderSettings
import com.kal9941.forca.shared.reminder.reminderSchedule
import com.kal9941.forca.shared.auth.StoredAccount

/** Manual dependency container, one per process (spec §8: no DI framework for four repositories). */
class AppContainer(context: Context) {
    val supabase = createSupabase(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY)
    private val auth = SupabaseAuthGateway(supabase)
    val session = GuestSession(auth)
    val config = ConfigRepository(supabase)

    /** Forced update (R6-06): [MainActivity] checks it on every resume. */
    val versionGate = VersionGate(BuildConfig.VERSION_CODE, config::minVersionCode)
    val profile = ProfileRepository(supabase)

    /** Public nickname (`set_nickname`), set from Settings, Home or Ranking. */
    val nicknames = NicknameEditor(profile)

    /** Google link / D-34 switch / sign-out (R2) / deletion (R6-03). Every account change also clears [lastResult] (spec §6.1). */
    val account = AccountSession(auth, session, delete = profile::deleteAccount) { profile.mine() }

    /** Email + password accounts (R5-03, D-42). */
    val email = EmailAccount(auth, session) { profile.mine() }
    val games = GameRepository(supabase)
    val rankings = RankingRepository(supabase)

    /** Word of the day (`start_daily`, `daily_status`; R2 plan 3). */
    val daily = DailyRepository(supabase)

    /** "Modo escuro" from Settings, saved on this device; the app theme follows it. */
    private val store = PrefsSettingsStore(context)
    val theme = ThemeSettings(store)

    /** 9:00 word-of-the-day reminder (R5-02, D-41): the Settings switch and the WorkManager schedule. */
    val reminder = ReminderSettings(store)
    val reminderScheduler = ReminderScheduler(context)

    /** Schedules or cancels the reminder for the current setting, account and permission (never signs in). */
    suspend fun syncReminder() {
        val enabled = reminder.enabled.value
        val permitted = reminderScheduler.notificationsAllowed()
        // the session is read only when it matters: it waits for the saved session to restore
        val account = if (enabled && permitted) session.storedAccount() else StoredAccount.Unknown
        reminderSchedule(enabled, permitted, account)?.let { reminderScheduler.sync(it) }
    }

    /** Offline practice (R3-01): the bundled pack (`assets/practice/words.json`, D-24) and its played list. */
    val practice: PracticeDeck by lazy {
        PracticeDeck(parsePracticePack(context.assets.open("practice/words.json").bufferedReader().use { it.readText() }), store)
    }

    /** Validated internet, for the practice Result's "A internet voltou". */
    val connectivity = ConnectivityWatcher(context)

    /** The finished game handed from Game to Level up/Result (in memory; lost on process death → Home). */
    var lastResult: GameState? = null
}
