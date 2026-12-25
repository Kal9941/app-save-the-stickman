package com.kal9941.forca.navigation

import com.kal9941.forca.ui.screens.guide.guideStepText
import com.kal9941.forca.ui.screens.guide.exampleRanking
import com.kal9941.forca.ui.screens.guide.GuideWinScreen
import com.kal9941.forca.ui.screens.guide.GuideViewModel
import com.kal9941.forca.ui.screens.guide.GuideSignInScreen
import com.kal9941.forca.ui.screens.guide.GuideIntroScreen
import com.kal9941.forca.ui.screens.guide.GuideHistoryScreen
import com.kal9941.forca.ui.screens.guide.guideRankingText
import com.kal9941.forca.ui.screens.game.GuideOverlay
import com.kal9941.forca.ui.components.GuideBalloon
import com.kal9941.forca.ui.components.BalloonAction
import com.kal9941.forca.shared.ranking.RankingState
import com.kal9941.forca.shared.guide.opensGuide
import com.kal9941.forca.shared.guide.GuideStep
import com.kal9941.forca.shared.guide.GuideStage
import com.kal9941.forca.shared.game.GameViewState
import androidx.annotation.StringRes
import androidx.activity.compose.BackHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.createSavedStateHandle
import com.kal9941.forca.ui.screens.home.DailyTap
import com.kal9941.forca.ui.screens.result.DailyResultViewModel
import com.kal9941.forca.ui.screens.home.RankingTap
import com.kal9941.forca.ui.screens.home.dailyTap
import com.kal9941.forca.ui.screens.home.rankingTap
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.kal9941.forca.shared.ranking.ModerationResult
import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.ui.screens.ranking.RankingViewModel
import com.kal9941.forca.ui.screens.ranking.RankingScreen
import com.kal9941.forca.ui.components.LoginDialog
import com.kal9941.forca.ui.screens.nickname.NicknameNotice
import com.kal9941.forca.ui.screens.nickname.NicknameFlow
import com.kal9941.forca.ui.components.NicknameDialog
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.remember
import com.kal9941.forca.BuildConfig
import com.kal9941.forca.auth.CredentialManagerTokenSource
import com.kal9941.forca.shared.auth.GoogleOutcome
import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.ui.components.StandardDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.runtime.DisposableEffect
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.ui.screens.points.ScoringHelpScreen
import com.kal9941.forca.ui.screens.ranking.PlayerSheet
import com.kal9941.forca.ui.screens.ranking.RankingHistorySheet
import com.kal9941.forca.ui.screens.ranking.moderationNoticeRes
import com.kal9941.forca.ui.components.openTerms
import androidx.compose.ui.platform.LocalResources
import com.kal9941.forca.ui.screens.ranking.RankingTurnCard
import com.kal9941.forca.ui.screens.ranking.levelResetOnTurn
import com.kal9941.forca.ui.screens.points.ScoringHelpViewModel
import com.kal9941.forca.shared.auth.EmailError
import com.kal9941.forca.ui.screens.email.EmailActions
import com.kal9941.forca.ui.screens.email.EmailEvent
import com.kal9941.forca.ui.screens.email.EmailScreen
import com.kal9941.forca.ui.screens.email.EmailTab
import com.kal9941.forca.ui.screens.email.EmailViewModel
import com.kal9941.forca.reminder.rememberNotificationPermission
import com.kal9941.forca.shared.auth.StoredAccount
import android.os.Build
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.kal9941.forca.ui.screens.settings.NotifyTap
import com.kal9941.forca.ui.screens.settings.notifyRowChecked
import com.kal9941.forca.ui.screens.settings.notifyTap
import com.kal9941.forca.ui.screens.settings.openPrivacyPolicy
import com.kal9941.forca.ui.components.openUrl
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.kal9941.forca.AppContainer
import com.kal9941.forca.R
import com.kal9941.forca.shared.home.HomeState
import com.kal9941.forca.shared.config.LevelConfig
import com.kal9941.forca.shared.profile.monthlyLevel
import com.kal9941.forca.shared.config.GameRules
import com.kal9941.forca.shared.game.GameAction
import com.kal9941.forca.shared.game.GameEvent
import com.kal9941.forca.shared.game.GameState
import com.kal9941.forca.shared.game.resultSummary
import com.kal9941.forca.shared.home.LoadEvent
import com.kal9941.forca.ui.components.LoadingScreen
import com.kal9941.forca.ui.components.NoticeState
import com.kal9941.forca.ui.screens.game.GameScreen
import com.kal9941.forca.ui.screens.game.GameViewModel
import com.kal9941.forca.ui.screens.game.canOpenGame
import com.kal9941.forca.ui.screens.home.HomeScreen
import com.kal9941.forca.ui.screens.levelup.LevelUpScreen
import com.kal9941.forca.ui.screens.result.ResultScreen
import com.kal9941.forca.ui.screens.home.HomeViewModel
import com.kal9941.forca.ui.screens.offline.OfflineScreen
import com.kal9941.forca.ui.screens.points.PointsScreen
import com.kal9941.forca.ui.screens.points.PointsViewModel
import com.kal9941.forca.ui.language.chooseLanguage
import com.kal9941.forca.ui.language.currentLanguage
import com.kal9941.forca.ui.screens.settings.LanguageSheet
import com.kal9941.forca.ui.screens.settings.SettingsScreen
import com.kal9941.forca.ui.screens.settings.SettingsViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data object PointsRoute
/** "Como funciona a pontuação", from the "?" on Points (R5-04). */
@Serializable data object ScoringHelpRoute
@Serializable data object SettingsRoute

/** "Entrar com email" (R5-03); [tab] `create` | `signin`. */
@Serializable data class EmailRoute(val tab: String = "create")

/** [tab] `daily` | `weekly` | `monthly` (spec §5 `RankingRoute(tab)`; the old `overall` opens Mensal). */
@Serializable data class RankingRoute(val tab: String = "daily")
/** [daily] = the word of the day (`start_daily`, R2 plan 3); [practice] = offline practice (R3-01). The screen is the same. */
@Serializable data class GameRoute(val daily: Boolean = false, val practice: Boolean = false)
@Serializable data object ResultRoute

/** The guided first game and the screens after it (R6-10); one route, so leaving it or losing the process starts it over. */
@Serializable data object GuideRoute
@Serializable data object LevelUpRoute

/** No connection; [from] is the screen that failed, reopened by "Tentar de novo" (spec §5). */
@Serializable data class OfflineRoute(val from: String)

private const val FROM_HOME = "home"
private const val FROM_POINTS = "points"
private const val FROM_GAME = "game"
private const val FROM_DAILY = "daily"

/** App navigation; every transition comes from [Transitions] ([R-UISTD]). */
@Composable
fun ForcaNavHost(container: AppContainer, notices: NoticeState) {
    val nav = rememberNavController()
    DisposableEffect(nav) {
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            ForcaLog.event("screen", screenName(destination.route))
        }
        nav.addOnDestinationChangedListener(listener)
        onDispose { nav.removeOnDestinationChangedListener(listener) }
    }
    val errorText = stringResource(R.string.error_generic)
    NavHost(
        navController = nav,
        startDestination = HomeRoute,
        enterTransition = Transitions.enter,
        exitTransition = Transitions.exit,
        popEnterTransition = Transitions.popEnter,
        popExitTransition = Transitions.popExit,
    ) {
        composable<HomeRoute> { homeEntry ->
            // a second tap before the transition (Jogar, then the card) must not reuse the first Game entry
            // with the other variant's arguments (launchSingleTop sees one destination, R2-05 (9))
            val fromHome = { go: () -> Unit -> if (nav.currentBackStackEntry?.id == homeEntry.id) go() }
            val vm: HomeViewModel = viewModel(factory = viewModelFactory { initializer { HomeViewModel(container) } })
            val state by vm.state.collectAsStateWithLifecycle()
            ConsumeEvents(vm.events, nav, notices, errorText, FROM_HOME)
            // the entry leaves composition while away: runs again on return (and on rotation, which onLeft skips)
            LaunchedEffect(vm) { vm.onShown() }
            // back from the background (e.g. after 00:00 BRT): the card is re-read without a restart
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refreshDaily() }
            // back from the first finished daily: Android 13+ asks once for the 9:00 reminder (R5-02, artboard 34)
            val homeScope = rememberCoroutineScope()
            val permission = rememberNotificationPermission { granted ->
                if (granted) homeScope.launch { container.syncReminder() }
            }
            LaunchedEffect(vm) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permission.granted &&
                    container.reminder.takePermissionAsk(isAccount = container.session.storedAccount() == StoredAccount.Account)
                ) {
                    permission.request()
                }
            }
            val activity = LocalActivity.current
            DisposableEffect(vm) { onDispose { if (activity?.isChangingConfigurations != true) vm.onLeft() } }
            val qaErrorText = stringResource(R.string.error_qa_login)
            LaunchedEffect(state) { if (state is HomeState.Ready) vm.takeQaError()?.let { notices.error(qaErrorText) } }
            val resources = LocalResources.current
            LaunchedEffect(vm, resources) {
                for (points in vm.bonusArrived) notices.success(resources.getString(R.string.notice_bonus_arrived, points))
            }
            val google by vm.google.ui.collectAsStateWithLifecycle()
            val tokens = rememberGoogleTokens()
            ConsumeGoogleEvents(vm.google.events, notices)
            var askLogin by rememberSaveable { mutableStateOf(false) }
            when (val s = state) {
                HomeState.Loading -> LoadingScreen("home_loading_screen")
                else -> HomeScreen(
                    progress = (s as? HomeState.Ready)?.progress,
                    failed = s is HomeState.Error || s is HomeState.Offline,
                    onRetry = vm::reload,
                    onPlay = {
                        val guided = opensGuide((s as? HomeState.Ready)?.newPlayer == true, container.guide.seen)
                        fromHome { nav.navigate(if (guided) GuideRoute else GameRoute()) { launchSingleTop = true } }
                    },
                    onPoints = { nav.navigate(PointsRoute) },
                    isGuest = (s as? HomeState.Ready)?.isGuest ?: true,
                    googleBusy = google.busy,
                    onLogin = { askLogin = true },
                    onSettings = { nav.navigate(SettingsRoute) { launchSingleTop = true } },
                    nickname = (s as? HomeState.Ready)?.nickname,
                    onNickname = { vm.nickname.open(null) },
                    daily = (s as? HomeState.Ready)?.daily,
                    onDaily = {
                        when (dailyTap(s)) {
                            DailyTap.Play -> fromHome { nav.navigate(GameRoute(daily = true)) { launchSingleTop = true } }
                            DailyTap.Login -> askLogin = true
                            DailyTap.None -> Unit
                        }
                    },
                    onDailyRetry = vm::retryDaily,
                    onDailyNickname = { vm.nickname.open(null) },
                    onRanking = {
                        when (rankingTap(s)) {
                            RankingTap.Open -> nav.navigate(RankingRoute()) { launchSingleTop = true }
                            RankingTap.Login -> askLogin = true
                            RankingTap.None -> Unit
                        }
                    },
                )
            }
            if (askLogin) {
                LoginDialog(
                    onGoogle = { askLogin = false; tokens?.let(vm.google::start) },
                    onDismiss = { askLogin = false },
                    onEmail = { askLogin = false; fromHome { nav.navigate(EmailRoute()) } }.takeIf { BuildConfig.EMAIL_LOGIN_ENABLED },
                )
            }
            AccountInUseDialog(google.confirmPoints, onConfirm = { tokens?.let(vm.google::confirm) }, onDismiss = vm.google::dismiss)
            NicknameDialogHost(vm.nickname, notices)
        }
        composable<EmailRoute> { entry ->
            val initial = if (entry.toRoute<EmailRoute>().tab == "signin") EmailTab.SignIn else EmailTab.Create
            val vm: EmailViewModel = viewModel(factory = viewModelFactory { initializer { EmailViewModel(container, initial) } })
            val ui by vm.ui.collectAsStateWithLifecycle()
            val created = stringResource(R.string.notice_account_created)
            val linked = stringResource(R.string.notice_account_linked)
            val offline = stringResource(R.string.notice_offline)
            val rateLimited = stringResource(R.string.notice_rate_limited)
            val notConfirmed = stringResource(R.string.email_error_not_confirmed)
            val failed = stringResource(R.string.error_email)
            val unsent = stringResource(R.string.error_email_unsent)
            val noPassword = stringResource(R.string.notice_password_not_set)
            LaunchedEffect(vm) {
                for (event in vm.events) {
                    when (event) {
                        is EmailEvent.Done -> {
                            nav.navigate(HomeRoute) { popUpTo<HomeRoute> { inclusive = true } }
                            if (!event.passwordSaved) notices.info(noPassword)
                            else notices.success(if (event.created) created else linked)
                        }
                        is EmailEvent.Notice -> when (event.error) {
                            EmailError.Offline -> notices.offline(offline)
                            EmailError.RateLimited -> notices.info(rateLimited)
                            EmailError.EmailNotConfirmed -> notices.info(notConfirmed)
                            EmailError.SendFailed -> notices.error(unsent)
                            else -> notices.error(failed)
                        }
                    }
                }
            }
            val leave = { if (nav.currentBackStackEntry?.id == entry.id) nav.popBackStack() }
            EmailScreen(
                ui,
                EmailActions(
                    onBack = { if (!vm.back()) leave() },
                    onTab = vm::onTab,
                    onEmail = vm::onEmail,
                    onPassword = vm::onPassword,
                    onCode = vm::onCode,
                    onNewPassword = vm::onNewPassword,
                    onCreate = vm::create,
                    onSignIn = vm::signIn,
                    onForgot = vm::forgot,
                    onConfirm = vm::confirmCode,
                    onSaveNewPassword = vm::saveNewPassword,
                    onResend = vm::resend,
                    onChangeEmail = { vm.back() },
                ),
            )
            AccountInUseDialog(ui.confirmPoints, onConfirm = vm::confirmDiscard, onDismiss = vm::dismissDiscard)
        }
        composable<SettingsRoute> {
            val vm: SettingsViewModel = viewModel(factory = viewModelFactory { initializer { SettingsViewModel(container) } })
            val dark by vm.darkMode.collectAsStateWithLifecycle()
            val account by vm.account.collectAsStateWithLifecycle()
            val google by vm.google.ui.collectAsStateWithLifecycle()
            val signingOut by vm.signingOut.collectAsStateWithLifecycle()
            val reminderOn by vm.reminderEnabled.collectAsStateWithLifecycle()
            val permission = rememberNotificationPermission { granted -> if (granted) vm.setReminder(true) }
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.syncReminder() }
            val tokens = rememberGoogleTokens()
            val freshHome = { nav.navigate(HomeRoute) { popUpTo<HomeRoute> { inclusive = true } } }
            ConsumeGoogleEvents(vm.google.events, notices, onChanged = freshHome)
            val loggedOut = stringResource(R.string.notice_logged_out)
            val offline = stringResource(R.string.notice_offline)
            LaunchedEffect(vm) {
                for (error in vm.signOutResults) {
                    when (error) {
                        null -> { freshHome(); notices.success(loggedOut) }
                        AppError.Offline -> notices.offline(offline)
                        else -> notices.error(errorText)
                    }
                }
            }
            val deleting by vm.deleting.collectAsStateWithLifecycle()
            val accountDeleted = stringResource(R.string.notice_account_deleted)
            val dataDeleted = stringResource(R.string.notice_data_deleted)
            val accountKept = stringResource(R.string.error_delete_account)
            val dataKept = stringResource(R.string.error_delete_data)
            LaunchedEffect(vm) {
                for ((wasGuest, error) in vm.deleteResults) {
                    when (error) {
                        null -> { freshHome(); notices.success(if (wasGuest) dataDeleted else accountDeleted) }
                        AppError.Offline -> notices.offline(offline)
                        else -> notices.error(if (wasGuest) dataKept else accountKept)
                    }
                }
            }
            val context = LocalContext.current
            val privacyError = stringResource(R.string.error_privacy)
            val language = currentLanguage()
            var choosingLanguage by remember { mutableStateOf(false) }
            if (choosingLanguage) {
                LanguageSheet(
                    language,
                    onChoose = { choosingLanguage = false; chooseLanguage(it) },
                    onClose = { choosingLanguage = false },
                )
            }
            SettingsScreen(
                darkMode = dark,
                onDarkMode = vm::setDarkMode,
                notifyChecked = notifyRowChecked(reminderOn, permission.granted),
                onNotify = { on ->
                    when (notifyTap(on, permission.granted, vm.reminderAsked(), permission.rationale())) {
                        NotifyTap.Toggle -> vm.setReminder(on)
                        NotifyTap.RequestPermission -> { vm.markReminderAsked(); permission.request() }
                        NotifyTap.OpenSystemSettings -> { vm.setReminder(true); permission.openSystemSettings() }
                    }
                },
                account = account,
                googleBusy = google.busy,
                signingOut = signingOut,
                version = BuildConfig.VERSION_NAME,
                onBack = { if (!google.busy) nav.popBackStack() },
                onGoogle = { tokens?.let(vm.google::start) },
                onSwitchAccount = { tokens?.let(vm.google::switchAccount) },
                onSignOut = vm::signOut,
                onNickname = { vm.nickname.open(account.nickname, account.changesLeft) },
                onEmail = { nav.navigate(EmailRoute()) { launchSingleTop = true } }.takeIf { BuildConfig.EMAIL_LOGIN_ENABLED },
                deleting = deleting,
                onDelete = vm::deleteAccount,
                onPrivacy = { openPrivacyPolicy(open = { openUrl(context, it) }, onError = { notices.error(privacyError) }) },
                language = language.takeIf { BuildConfig.LANGUAGES_ENABLED },
                onLanguage = { choosingLanguage = true },
                onHowTo = { nav.navigate(GuideRoute) { launchSingleTop = true } }
                    .takeIf { rememberRules(container)?.welcomeBonusPoints != null },
            )
            AccountInUseDialog(google.confirmPoints, onConfirm = { tokens?.let(vm.google::confirm) }, onDismiss = vm.google::dismiss)
            NicknameDialogHost(vm.nickname, notices)
        }
        composable<RankingRoute> { entry ->
            val initial = RankingKind.fromArg(entry.toRoute<RankingRoute>().tab)
            val vm: RankingViewModel = viewModel(factory = viewModelFactory { initializer { RankingViewModel(container, initial, createSavedStateHandle()) } })
            RankingContent(
                vm, container, notices,
                onBack = { nav.popBackStack() },
                // a guest here (e.g. signed out elsewhere, process death): back Home, no error to show
                // pop only this entry, once: a second JF015 during the exit animation must not pop Home
                onGuest = { if (nav.currentBackStackEntry?.id == entry.id) nav.popBackStack() },
            )
        }
        composable<PointsRoute> {
            val vm: PointsViewModel = viewModel(factory = viewModelFactory { initializer { PointsViewModel(container) } })
            val state by vm.state.collectAsStateWithLifecycle()
            ConsumeEvents(vm.events, nav, notices, errorText, FROM_POINTS)
            PointsScreen(state, onBack = { nav.popBackStack() }, onRetry = vm::reload, onHelp = { nav.navigate(ScoringHelpRoute) { launchSingleTop = true } })
        }
        composable<ScoringHelpRoute> {
            val vm: ScoringHelpViewModel = viewModel(factory = viewModelFactory { initializer { ScoringHelpViewModel(container) } })
            val state by vm.state.collectAsStateWithLifecycle()
            ScoringHelpScreen(state, onBack = { nav.popBackStack() }, onRetry = vm::load)
        }
        composable<GameRoute> { entry ->
            val route = entry.toRoute<GameRoute>()
            val daily = route.daily
            val opens = remember { canOpenGame(route.practice, hasPack = route.practice && container.practice() != null) }
            if (!opens) {
                LaunchedEffect(Unit) { if (nav.currentBackStackEntry?.id == entry.id) nav.popBackStack() }
                return@composable
            }
            val vm: GameViewModel = viewModel(factory = viewModelFactory { initializer { GameViewModel(container, daily, route.practice) } })
            val view by vm.state.collectAsStateWithLifecycle()
            ConsumeGameEvents(vm.events, nav, notices, container, daily, entry.id)
            GameScreen(
                view = view,
                onKey = vm::guess,
                onBack = { nav.popBackStack() },
                onHint = vm::requestHint,
                onConfirmHint = vm::confirmHint,
                onDismissHint = vm::dismissHint,
            )
        }
        composable<GuideRoute> { entry -> GuideContent(container, nav, notices, entry.id) }
        composable<LevelUpRoute> {
            val game = container.lastResult
            val levels = rememberLevels(container)
            if (game?.profile == null) { GoHome(nav); return@composable }
            LevelUpScreen(
                level = game.profile!!.level,
                config = levels.firstOrNull { it.level == game.profile!!.level },
                onContinue = { nav.navigate(ResultRoute) { popUpTo<LevelUpRoute> { inclusive = true }; launchSingleTop = true } },
            )
        }
        composable<ResultRoute> { entry ->
            val game = container.lastResult
            if (game == null) { GoHome(nav); return@composable }
            if (game.isPractice) { PracticeResult(game, container, nav, entry.id); return@composable }
            val levels = rememberLevels(container)
            val dailyVm: DailyResultViewModel? = if (game.isDaily) {
                viewModel(factory = viewModelFactory { initializer { DailyResultViewModel(container, game) } })
            } else {
                null
            }
            val place = dailyVm?.place?.collectAsStateWithLifecycle()?.value
            val streak = dailyVm?.streak?.collectAsStateWithLifecycle()?.value
            ResultScreen(
                summary = resultSummary(game, levels, rememberRules(container)?.let { monthlyLevel(it, null) } == true),
                onNext = { nav.navigate(GameRoute()) { popUpTo<ResultRoute> { inclusive = true }; launchSingleTop = true } },
                onHome = { nav.navigate(HomeRoute) { popUpTo<HomeRoute> { inclusive = true } } },
                place = place,
                streak = streak,
                // Result leaves the stack: back from Ranking goes Home, as from the Result itself
                onRanking = { nav.navigate(RankingRoute(RankingKind.Daily.arg)) { popUpTo<HomeRoute>(); launchSingleTop = true } },
                onNickname = { dailyVm?.nickname?.open(null) },
            )
            dailyVm?.let { NicknameDialogHost(it.nickname, notices) }
        }
        composable<OfflineRoute> { entry ->
            val from = entry.toRoute<OfflineRoute>().from
            // a language without its pack yet offers no practice (R6-09)
            val hasPack = remember { container.practice() != null }
            val practice = { nav.navigate(GameRoute(practice = true)) { launchSingleTop = true } }
            OfflineScreen(onPractice = practice.takeIf { hasPack }, onRetry = {
                val target: Any = when (from) {
                    FROM_POINTS -> PointsRoute
                    FROM_GAME -> GameRoute()
                    FROM_DAILY -> GameRoute(daily = true)
                    else -> HomeRoute
                }
                nav.navigate(target) { popUpTo<OfflineRoute> { inclusive = true }; launchSingleTop = true }
            })
        }
    }
}

/**
 * One-shot reaction to a failed load: Offline replaces the failing screen (so back never loops into
 * it); any other failure becomes an error notice ([R-UISTD] §13). Events are consumed once, so
 * rotation or returning to the screen never repeats them.
 */
@Composable
private fun ConsumeEvents(
    events: ReceiveChannel<LoadEvent>,
    nav: NavHostController,
    notices: NoticeState,
    errorText: String,
    from: String,
) {
    LaunchedEffect(events) {
        for (event in events) {
            when (event) {
                LoadEvent.Offline -> nav.navigate(OfflineRoute(from)) {
                    if (from == FROM_POINTS) popUpTo<PointsRoute> { inclusive = true }
                    else popUpTo<HomeRoute> { inclusive = true }
                    launchSingleTop = true
                }
                is LoadEvent.Failed -> notices.error(errorText)
            }
        }
    }
}

/**
 * The ranking with its sheets and dialogs. In the guided first game (R6-10) [guide] speaks over the player's row, the
 * turn card stays for the next visit, and any failed load goes to [onFailed] instead of a notice.
 */
@Composable
private fun RankingContent(
    vm: RankingViewModel,
    container: AppContainer,
    notices: NoticeState,
    onBack: () -> Unit,
    onGuest: () -> Unit = {},
    onFailed: (() -> Unit)? = null,
    guide: (@Composable (RankingState) -> Unit)? = null,
) {
    val errorText = stringResource(R.string.error_generic)
    val state by vm.state.collectAsStateWithLifecycle()
    val tab by vm.tab.collectAsStateWithLifecycle()
    val offline = stringResource(R.string.notice_offline)
    LaunchedEffect(vm) {
        for (event in vm.events) {
            when {
                onFailed != null -> onFailed()
                event == LoadEvent.Offline -> notices.offline(offline)
                event is LoadEvent.Failed && event.error == AppError.Contract("JF015") -> onGuest()
                else -> notices.error(errorText)
            }
        }
    }
    RankingScreen(
        state = state,
        tab = tab,
        onTab = vm::select,
        onBack = onBack,
        onRetry = vm::reload,
        onChooseNickname = { vm.nickname.open(null) },
        onHistory = { vm.openHistory() },
        onPlayer = vm.player::open,
        guide = guide?.let { say -> { say(state) } },
    )
    val player by vm.player.ui.collectAsStateWithLifecycle()
    PlayerSheet(
        player, tab,
        onAskReport = vm.player::askReport, onReport = vm.player::report,
        onHide = vm.player::hide, onShow = vm.player::show, onClose = vm.player::close,
    )
    ConsumeModerationEvents(vm.player.events, notices)
    val turn by vm.turn.collectAsStateWithLifecycle()
    val monthlyFrom = rememberRules(container)?.monthlyLevelFrom
    if (guide == null) turn?.let {
        RankingTurnCard(
            it, onGo = vm::turnGo, onHistory = vm::turnHistory, onDismiss = vm::turnDismiss,
            levelReset = levelResetOnTurn(it.kind, it.periodStart, monthlyFrom),
        )
    }
    val history by vm.history.collectAsStateWithLifecycle()
    RankingHistorySheet(history, onRetry = vm::openHistory, onClose = vm::closeHistory)
    NicknameDialogHost(vm.nickname, notices)
}

/** The guided first game (R6-10): the real game screen with the guide over it, then bonus, sign-in, ranking and history. */
@Composable
private fun GuideContent(container: AppContainer, nav: NavHostController, notices: NoticeState, entryId: String) {
    val vm: GuideViewModel = viewModel(factory = viewModelFactory { initializer { GuideViewModel(container, createSavedStateHandle()) } })
    val ui by vm.ui.collectAsStateWithLifecycle()
    val google by vm.google.ui.collectAsStateWithLifecycle()
    val tokens = rememberGoogleTokens()
    ConsumeGoogleEvents(vm.google.events, notices)
    val here = { go: () -> Unit -> if (nav.currentBackStackEntry?.id == entryId) go() }
    // Home still loaded below: it reloads quietly and shows the new points, even without connection
    val leave = { here { if (!nav.popBackStack<HomeRoute>(inclusive = false)) nav.popBackStack() } }
    // after a sign-in Home must start again
    val freshHome = { here { nav.navigate(HomeRoute) { popUpTo(nav.graph.id) { inclusive = true } } } }
    val skip = {
        vm.tap {
            here {
                vm.skip()
                nav.navigate(GameRoute()) { popUpTo<HomeRoute>(); launchSingleTop = true }
            }
        }
    }
    val startError = stringResource(R.string.error_start)
    LaunchedEffect(vm) { for (failed in vm.loadFailed) { notices.error(startError); leave() } }
    if (ui.stage == GuideStage.Done) {
        LaunchedEffect(Unit) { leave() }
        return
    }
    val game = ui.game
    val config = ui.config
    if (game == null || config == null) {
        LoadingScreen("guide_loading_screen")
        return
    }
    when (ui.stage) {
        GuideStage.Play -> if (game.step == GuideStep.Intro) {
            GuideIntroScreen(onStart = vm::start, onSkip = skip, onBack = leave)
        } else {
            GameScreen(
                view = GameViewState(game = game.toState(), profile = ui.profile, loading = false),
                onKey = vm::guess,
                onBack = leave,
                onHint = vm::hint,
                onConfirmHint = {},
                onDismissHint = {},
                guide = GuideOverlay(game, guideStepText(game), ui.nudges, vm::start, vm::retry, skip, vm::nudge),
            )
        }
        GuideStage.Win -> GuideWinScreen(
            game.script.word.word, game.toState().errorsLeft, ui.bonus, config,
            onContinue = { vm.tap { vm.next(GuideStage.Win) } }, onBack = { vm.leaveWin(); leave() },
        )
        GuideStage.SignIn -> {
            GuideSignInScreen(
                google.busy, onGoogle = { vm.tap { tokens?.let(vm.google::start) } },
                onLater = { vm.tap { vm.next(GuideStage.SignIn) } }, onBack = leave,
            )
            AccountInUseDialog(google.confirmPoints, onConfirm = { tokens?.let(vm.google::confirm) }, onDismiss = vm.google::dismiss)
        }
        GuideStage.Ranking -> {
            val ranking: RankingViewModel = viewModel(
                factory = viewModelFactory { initializer { RankingViewModel(container, RankingKind.Daily, createSavedStateHandle()) } },
            )
            BackHandler(onBack = freshHome)
            RankingContent(ranking, container, notices, onBack = freshHome, onFailed = { vm.next(GuideStage.Ranking) }) { state ->
                RankingBalloon(guideRankingText((state as? RankingState.Ready)?.view?.me)) { vm.tap { vm.next(GuideStage.Ranking) } }
            }
        }
        GuideStage.RankingExample -> {
            BackHandler(onBack = freshHome)
            val resources = LocalResources.current
            val view = exampleRanking(
                config.rules.welcomeBonusPoints ?: 0,
                player = { resources.getString(R.string.guide_example_player, it) },
                me = stringResource(R.string.guide_example_me),
            )
            RankingScreen(
                RankingState.Ready(view), RankingKind.Daily, onTab = {}, onBack = freshHome, onRetry = {}, onChooseNickname = {},
                onHistory = {}, onPlayer = {}, example = true,
                guide = { RankingBalloon(R.string.guide_ranking_example) { vm.tap { vm.next(GuideStage.RankingExample) } } },
            )
        }
        GuideStage.History -> GuideHistoryScreen(
            onPlay = { vm.tap { here { nav.navigate(HomeRoute) { popUpTo(nav.graph.id) { inclusive = true } }; nav.navigate(GameRoute()) } } },
            onHome = { vm.tap(freshHome) },
        )
        GuideStage.Done -> Unit // handled above
    }
}

@Composable
private fun RankingBalloon(@StringRes text: Int, onNext: () -> Unit) =
    GuideBalloon(stringResource(text), action = BalloonAction(stringResource(R.string.guide_got_it), "guide_button_next", onClick = onNext))

/** Credential Manager picker bound to the current Activity; null outside one (previews). */
@Composable
private fun rememberGoogleTokens(): CredentialManagerTokenSource? {
    val activity = LocalActivity.current
    return remember(activity) { activity?.let { CredentialManagerTokenSource(it, BuildConfig.GOOGLE_WEB_CLIENT_ID) } }
}

/** D-34: the Google account already has progress; confirming discards this guest's [points]. */
@Composable
private fun AccountInUseDialog(points: Int?, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    if (points == null) return
    StandardDialog(
        tagPrefix = "account",
        title = stringResource(R.string.account_in_use_title),
        body = stringResource(R.string.account_in_use_body, points),
        confirmText = stringResource(R.string.account_in_use_confirm),
        cancelText = stringResource(R.string.account_in_use_cancel),
        confirmDanger = true,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

/**
 * Google sign-in outcomes as notices (spec §6.2); NeedsConfirm is the D-34 dialog, Cancelled is silent.
 * [onChanged] runs after Linked/Switched, before the notice (Settings leaves to a fresh Home).
 */
/** The nickname dialog of a screen plus its one-shot notices (saved / offline / error). */
@Composable
private fun NicknameDialogHost(flow: NicknameFlow, notices: NoticeState) {
    val ui by flow.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val termsError = stringResource(R.string.error_terms)
    NicknameDialog(
        ui, onSave = flow::save, onEdited = flow::edited, onDismiss = flow::dismiss, onStore = flow::openStore,
        onTerms = { openTerms(open = { openUrl(context, it) }, onError = { notices.error(termsError) }) },
    )
    val saved = stringResource(R.string.notice_nickname_saved)
    val offline = stringResource(R.string.notice_offline)
    val failed = stringResource(R.string.error_nickname)
    val storeSoon = stringResource(R.string.nickname_store_soon)
    LaunchedEffect(flow) {
        for (notice in flow.events) {
            when (notice) {
                NicknameNotice.Saved -> notices.success(saved)
                NicknameNotice.Offline -> notices.offline(offline)
                NicknameNotice.Failed -> notices.error(failed)
                NicknameNotice.StoreSoon -> notices.info(storeSoon)
            }
        }
    }
}

/** Report, hide and show outcomes as notices (R6-08). */
@Composable
private fun ConsumeModerationEvents(events: ReceiveChannel<ModerationResult>, notices: NoticeState) {
    val resources = LocalResources.current
    LaunchedEffect(events, resources) {
        for (result in events) {
            val text = resources.getString(moderationNoticeRes(result))
            when (result) {
                ModerationResult.Reported, ModerationResult.Hidden, ModerationResult.Shown -> notices.success(text)
                ModerationResult.Changed, ModerationResult.DailyLimit, ModerationResult.WeeklyLimit -> notices.info(text)
                is ModerationResult.Failed -> if (result.error == AppError.Offline) notices.offline(text) else notices.error(text)
            }
        }
    }
}

@Composable
private fun ConsumeGoogleEvents(events: ReceiveChannel<GoogleOutcome>, notices: NoticeState, onChanged: () -> Unit = {}) {
    val linked = stringResource(R.string.notice_account_linked)
    val noAccount = stringResource(R.string.notice_no_google_account)
    val offline = stringResource(R.string.notice_offline)
    val failed = stringResource(R.string.error_google)
    LaunchedEffect(events) {
        for (outcome in events) {
            when (outcome) {
                GoogleOutcome.Linked, GoogleOutcome.Switched -> { onChanged(); notices.success(linked) }
                GoogleOutcome.NoAccount -> notices.info(noAccount)
                is GoogleOutcome.Failed -> if (outcome.error == AppError.Offline) notices.offline(offline) else notices.error(failed)
                GoogleOutcome.Cancelled, is GoogleOutcome.NeedsConfirm -> Unit
            }
        }
    }
}

/** Game outcomes: notices for failures, Offline replacing Game, finished game handed to the result flow. */
@Composable
private fun ConsumeGameEvents(
    events: ReceiveChannel<GameEvent>,
    nav: NavHostController,
    notices: NoticeState,
    container: AppContainer,
    daily: Boolean,
    entryId: String,
) {
    // pop only this Game entry, once: a late event during the exit animation must not pop Home (as Ranking, 7944ded)
    val leave = { if (nav.currentBackStackEntry?.id == entryId) nav.popBackStack() }
    val resumed = stringResource(R.string.notice_resumed)
    val expired = stringResource(R.string.notice_daily_expired)
    val letter = stringResource(R.string.error_letter)
    val hint = stringResource(R.string.error_hint)
    val start = stringResource(R.string.error_start)
    val noWord = stringResource(R.string.error_no_word)
    LaunchedEffect(events) {
        for (event in events) {
            when (event) {
                GameEvent.Resumed -> notices.info(resumed)
                GameEvent.DailyExpired -> { notices.info(expired); leave() }
                GameEvent.LoginRequired -> leave()
                GameEvent.Offline -> nav.navigate(OfflineRoute(if (daily) FROM_DAILY else FROM_GAME)) {
                    popUpTo<GameRoute> { inclusive = true }
                    launchSingleTop = true
                }
                GameEvent.NoWord -> { notices.error(noWord); leave() }
                is GameEvent.Failed -> when (event.action) {
                    GameAction.Start -> { notices.error(start); leave() }
                    GameAction.Guess -> notices.error(letter)
                    GameAction.Hint -> notices.error(hint)
                }
                is GameEvent.Finished -> {
                    container.lastResult = event.game
                    val next: Any = if (event.game.profile?.leveledUp == true) LevelUpRoute else ResultRoute
                    nav.navigate(next) { popUpTo<GameRoute> { inclusive = true }; launchSingleTop = true }
                }
            }
        }
    }
}

/**
 * Practice Result (R3 artboards 27/28): no levels read (no network); back/exit → the Offline screen below it,
 * popped once (a second tap must not empty the stack); "Jogar valendo pontos" → Home + a normal game, the
 * practice gone (Offline may be the only entry when the app opened without internet).
 */
@Composable
private fun PracticeResult(game: GameState, container: AppContainer, nav: NavHostController, entryId: String) {
    // read once on arrival: the buttons must not swap under the player's finger when the connection returns
    val online = remember { container.connectivity.online.value }
    ResultScreen(
        summary = resultSummary(game, emptyList()),
        onNext = { nav.navigate(GameRoute(practice = true)) { popUpTo<ResultRoute> { inclusive = true }; launchSingleTop = true } },
        onHome = { if (nav.currentBackStackEntry?.id == entryId) nav.popBackStack() },
        online = online,
        onPlayOnline = {
            if (nav.currentBackStackEntry?.id == entryId) {
                nav.navigate(HomeRoute) { popUpTo(nav.graph.id) { inclusive = true } }
                nav.navigate(GameRoute())
            }
        },
    )
}

/** Game rules for display (cached by ConfigRepository since Home); null while loading or on failure. */
@Composable
private fun rememberRules(container: AppContainer): GameRules? {
    val rules by produceState<GameRules?>(null, container) {
        value = try {
            container.config.load().rules
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }
    return rules
}

/** Level thresholds for display (cached by ConfigRepository since Home); empty while loading or on failure. */
@Composable
private fun rememberLevels(container: AppContainer): List<LevelConfig> {
    val levels by produceState(emptyList<LevelConfig>(), container) {
        value = try {
            container.config.load().levels
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyList()
        }
    }
    return levels
}

/** `com.kal9941.forca.navigation.OfflineRoute/{from}` → `Offline` (the log names screens, not classes). */
internal fun screenName(route: String?): String =
    route?.substringBefore('/')?.substringBefore('?')?.substringAfterLast('.')?.removeSuffix("Route")?.ifEmpty { null } ?: "?"

/** A result screen opened without its game (process death): back to a fresh Home. */
@Composable
private fun GoHome(nav: NavHostController) {
    LaunchedEffect(Unit) { nav.navigate(HomeRoute) { popUpTo(nav.graph.id) { inclusive = true } } }
}
