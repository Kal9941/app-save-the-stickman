package com.kal9941.forca.shared.home

import com.kal9941.forca.shared.config.LevelConfig
import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.core.classify
import com.kal9941.forca.shared.daily.DailyCardState
import com.kal9941.forca.shared.daily.toCard
import com.kal9941.forca.shared.profile.LevelProgress
import com.kal9941.forca.shared.profile.Profile
import com.kal9941.forca.shared.profile.levelProgress
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface HomeState {
    data object Loading : HomeState
    data class Ready(
        val progress: LevelProgress,
        val isGuest: Boolean = true,
        val nickname: String? = null,
        val daily: DailyCardState = DailyCardState.Locked,
    ) : HomeState
    data object Offline : HomeState
    data class Error(val error: AppError) : HomeState
}

/** Loads Home: session → config + profile → progress. Failures also emit one [LoadEvent]. */
class HomeLoader(private val sources: AppSources) {
    private val _state = MutableStateFlow<HomeState>(HomeState.Loading)
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _events = Channel<LoadEvent>(Channel.BUFFERED)
    val events: ReceiveChannel<LoadEvent> = _events

    /** [quiet]: a refresh while Ready (back on Home, nickname saved) — a failure keeps Ready and emits nothing. */
    suspend fun load(quiet: Boolean = false) {
        val shown = _state.value
        if (shown !is HomeState.Ready) _state.value = HomeState.Loading
        _state.value = try {
            val (config, profile, guest) = sources.withSession { Triple(config(), profile(), isGuest()) }
            HomeState.Ready(progressFor(profile, config.levels), guest, profile.nickname, if (guest) DailyCardState.Locked else dailyCard())
        } catch (t: Throwable) {
            val error = classify(t) // rethrows cancellation
            if (quiet && shown is HomeState.Ready) return
            _events.trySend(error.toEvent())
            if (error == AppError.Offline) HomeState.Offline else HomeState.Error(error)
        }
    }

    /** Re-reads only the word-of-the-day card (Home shown again, app back to the foreground, 00:00 BRT). */
    suspend fun refreshDaily() {
        val shown = _state.value
        if (shown !is HomeState.Ready || shown.isGuest) return
        val card = dailyCard()
        val now = _state.value // a full load may have replaced it meanwhile (account change)
        if (now is HomeState.Ready && !now.isGuest) _state.value = now.copy(daily = card)
    }

    /** A `daily_status` failure never fails Home (Review Focus 1): the card offers a retry instead. */
    private suspend fun dailyCard(): DailyCardState = try {
        sources.dailyStatus().also { ForcaLog.event("daily", it.state) }.toCard()
    } catch (t: Throwable) {
        classify(t) // rethrows cancellation
        DailyCardState.Failed
    }
}

/**
 * Progress shown for a profile. The db's level is authoritative; when it disagrees with the
 * thresholds (config changed), the bar is computed inside the profile's own level band.
 */
fun progressFor(profile: Profile, levels: List<LevelConfig>): LevelProgress {
    val byThreshold = levelProgress(profile.totalPoints, levels)
    if (byThreshold.level == profile.level || levels.isEmpty()) return byThreshold
    val sorted = levels.sortedBy { it.minPoints }
    val current = sorted.firstOrNull { it.level == profile.level } ?: return byThreshold.copy(level = profile.level)
    val next = sorted.firstOrNull { it.minPoints > current.minPoints }
        ?: return LevelProgress(profile.level, profile.totalPoints, null, null, 0, 1f)
    val span = (next.minPoints - current.minPoints).coerceAtLeast(1)
    return LevelProgress(
        level = profile.level,
        points = profile.totalPoints,
        nextLevel = next.level,
        nextMinPoints = next.minPoints,
        missing = (next.minPoints - profile.totalPoints).coerceAtLeast(0),
        fraction = ((profile.totalPoints - current.minPoints).toFloat() / span).coerceIn(0f, 1f),
    )
}
