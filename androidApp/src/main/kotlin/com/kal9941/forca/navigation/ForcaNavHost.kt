package com.kal9941.forca.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.kal9941.forca.AppContainer
import com.kal9941.forca.R
import com.kal9941.forca.shared.home.HomeState
import com.kal9941.forca.shared.config.LevelConfig
import com.kal9941.forca.shared.game.GameAction
import com.kal9941.forca.shared.game.GameEvent
import com.kal9941.forca.shared.game.resultSummary
import com.kal9941.forca.shared.home.LoadEvent
import com.kal9941.forca.ui.components.LoadingScreen
import com.kal9941.forca.ui.components.NoticeState
import com.kal9941.forca.ui.screens.game.GameScreen
import com.kal9941.forca.ui.screens.game.GameViewModel
import com.kal9941.forca.ui.screens.home.HomeScreen
import com.kal9941.forca.ui.screens.levelup.LevelUpScreen
import com.kal9941.forca.ui.screens.result.ResultScreen
import com.kal9941.forca.ui.screens.home.HomeViewModel
import com.kal9941.forca.ui.screens.offline.OfflineScreen
import com.kal9941.forca.ui.screens.points.PointsScreen
import com.kal9941.forca.ui.screens.points.PointsViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data object PointsRoute
@Serializable data object GameRoute
@Serializable data object ResultRoute
@Serializable data object LevelUpRoute

/** No connection; [from] is the screen that failed, reopened by "Tentar de novo" (spec §5). */
@Serializable data class OfflineRoute(val from: String)

private const val FROM_HOME = "home"
private const val FROM_POINTS = "points"
private const val FROM_GAME = "game"

/** App navigation; every transition comes from [Transitions] ([R-UISTD]). */
@Composable
fun ForcaNavHost(container: AppContainer, notices: NoticeState) {
    val nav = rememberNavController()
    val errorText = stringResource(R.string.error_generic)
    NavHost(
        navController = nav,
        startDestination = HomeRoute,
        enterTransition = Transitions.enter,
        exitTransition = Transitions.exit,
        popEnterTransition = Transitions.popEnter,
        popExitTransition = Transitions.popExit,
    ) {
        composable<HomeRoute> {
            val vm: HomeViewModel = viewModel(factory = viewModelFactory { initializer { HomeViewModel(container) } })
            val state by vm.state.collectAsStateWithLifecycle()
            ConsumeEvents(vm.events, nav, notices, errorText, FROM_HOME)
            val qaErrorText = stringResource(R.string.error_qa_login)
            LaunchedEffect(state) { if (state is HomeState.Ready) vm.takeQaError()?.let { notices.error(qaErrorText) } }
            when (val s = state) {
                HomeState.Loading -> LoadingScreen("home_loading_screen")
                else -> HomeScreen(
                    progress = (s as? HomeState.Ready)?.progress,
                    failed = s is HomeState.Error || s is HomeState.Offline,
                    onRetry = vm::reload,
                    onPlay = { nav.navigate(GameRoute) { launchSingleTop = true } },
                    onPoints = { nav.navigate(PointsRoute) },
                )
            }
        }
        composable<PointsRoute> {
            val vm: PointsViewModel = viewModel(factory = viewModelFactory { initializer { PointsViewModel(container) } })
            val state by vm.state.collectAsStateWithLifecycle()
            ConsumeEvents(vm.events, nav, notices, errorText, FROM_POINTS)
            PointsScreen(state, onBack = { nav.popBackStack() }, onRetry = vm::reload)
        }
        composable<GameRoute> {
            val vm: GameViewModel = viewModel(factory = viewModelFactory { initializer { GameViewModel(container) } })
            val view by vm.state.collectAsStateWithLifecycle()
            ConsumeGameEvents(vm.events, nav, notices, container)
            GameScreen(
                view = view,
                onKey = vm::guess,
                onBack = { nav.popBackStack() },
                onHint = vm::requestHint,
                onConfirmHint = vm::confirmHint,
                onDismissHint = vm::dismissHint,
            )
        }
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
        composable<ResultRoute> {
            val game = container.lastResult
            val levels = rememberLevels(container)
            if (game == null) { GoHome(nav); return@composable }
            ResultScreen(
                summary = resultSummary(game, levels),
                onNext = { nav.navigate(GameRoute) { popUpTo<ResultRoute> { inclusive = true }; launchSingleTop = true } },
                onHome = { nav.navigate(HomeRoute) { popUpTo<HomeRoute> { inclusive = true } } },
            )
        }
        composable<OfflineRoute> { entry ->
            val from = entry.toRoute<OfflineRoute>().from
            OfflineScreen(onRetry = {
                val target: Any = when (from) {
                    FROM_POINTS -> PointsRoute
                    FROM_GAME -> GameRoute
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

/** Game outcomes: notices for failures, Offline replacing Game, finished game handed to the result flow. */
@Composable
private fun ConsumeGameEvents(
    events: ReceiveChannel<GameEvent>,
    nav: NavHostController,
    notices: NoticeState,
    container: AppContainer,
) {
    val resumed = stringResource(R.string.notice_resumed)
    val letter = stringResource(R.string.error_letter)
    val hint = stringResource(R.string.error_hint)
    val start = stringResource(R.string.error_start)
    val noWord = stringResource(R.string.error_no_word)
    LaunchedEffect(events) {
        for (event in events) {
            when (event) {
                GameEvent.Resumed -> notices.info(resumed)
                GameEvent.Offline -> nav.navigate(OfflineRoute(FROM_GAME)) {
                    popUpTo<GameRoute> { inclusive = true }
                    launchSingleTop = true
                }
                GameEvent.NoWord -> { notices.error(noWord); nav.popBackStack() }
                is GameEvent.Failed -> when (event.action) {
                    GameAction.Start -> { notices.error(start); nav.popBackStack() }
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

/** A result screen opened without its game (process death): back to a fresh Home. */
@Composable
private fun GoHome(nav: NavHostController) {
    LaunchedEffect(Unit) { nav.navigate(HomeRoute) { popUpTo(nav.graph.id) { inclusive = true } } }
}
