package com.kal9941.forca.shared.points

import com.kal9941.forca.shared.config.GameConfig
import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.classify
import com.kal9941.forca.shared.home.AppSources
import com.kal9941.forca.shared.home.LoadEvent
import com.kal9941.forca.shared.home.progressFor
import com.kal9941.forca.shared.home.toEvent
import com.kal9941.forca.shared.home.withSession
import com.kal9941.forca.shared.profile.LevelProgress
import com.kal9941.forca.shared.profile.monthlyLevel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface PointsState {
    data object Loading : PointsState
    data class Ready(
        val progress: LevelProgress,
        val rows: List<LevelRow>,
        val config: GameConfig,
        val wordsSolved: Int,
        val isGuest: Boolean = true,
    ) : PointsState
    data class Failed(val error: AppError) : PointsState
}

/** Loads the Points screen behind a guaranteed session (also after process death on this screen). */
class PointsLoader(private val sources: AppSources) {
    private val _state = MutableStateFlow<PointsState>(PointsState.Loading)
    val state: StateFlow<PointsState> = _state.asStateFlow()

    private val _events = Channel<LoadEvent>(Channel.BUFFERED)
    val events: ReceiveChannel<LoadEvent> = _events

    suspend fun load() {
        _state.value = PointsState.Loading
        _state.value = try {
            val (config, profile, guest) = sources.withSession { Triple(config(), profile(), isGuest()) }
            PointsState.Ready(progressFor(profile, config.levels, monthlyLevel(config.rules, profile.monthStart)), pointsRows(profile, config), config, profile.wordsSolved, guest)
        } catch (t: Throwable) {
            val error = classify(t)
            _events.trySend(error.toEvent())
            PointsState.Failed(error)
        }
    }
}
