package com.kal9941.forca.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.kal9941.forca.shared.home.LoadEvent
import com.kal9941.forca.ui.components.LoadingScreen
import com.kal9941.forca.ui.components.NoticeState
import com.kal9941.forca.ui.screens.home.HomeScreen
import com.kal9941.forca.ui.screens.home.HomeViewModel
import com.kal9941.forca.ui.screens.offline.OfflineScreen
import com.kal9941.forca.ui.screens.points.PointsScreen
import com.kal9941.forca.ui.screens.points.PointsViewModel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data object PointsRoute

/** No connection; [from] is the screen that failed, reopened by "Tentar de novo" (spec §5). */
@Serializable data class OfflineRoute(val from: String)

private const val FROM_HOME = "home"
private const val FROM_POINTS = "points"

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
            when (val s = state) {
                HomeState.Loading -> LoadingScreen("home_loading_screen")
                else -> HomeScreen(
                    progress = (s as? HomeState.Ready)?.progress,
                    failed = s is HomeState.Error || s is HomeState.Offline,
                    onRetry = vm::reload,
                    onPlay = {},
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
        composable<OfflineRoute> { entry ->
            val from = entry.toRoute<OfflineRoute>().from
            OfflineScreen(onRetry = {
                val target: Any = if (from == FROM_POINTS) PointsRoute else HomeRoute
                nav.navigate(target) { popUpTo<OfflineRoute> { inclusive = true } }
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
