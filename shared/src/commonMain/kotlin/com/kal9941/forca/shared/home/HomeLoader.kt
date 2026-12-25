package com.kal9941.forca.shared.home

import com.kal9941.forca.shared.config.LevelConfig
import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.core.classify
import com.kal9941.forca.shared.daily.DailyCardState
import com.kal9941.forca.shared.daily.toCard
import com.kal9941.forca.shared.guide.isNewPlayer
import com.kal9941.forca.shared.profile.LevelProgress
import com.kal9941.forca.shared.profile.Profile
import com.kal9941.forca.shared.profile.monthlyLevel
import com.kal9941.forca.shared.profile.levelProgress
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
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
        /** Never played: "Jogar" opens the guided first game (R6-10). */
        val newPlayer: Boolean = false,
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
        val gen = ++generation
        val shown = _state.value
        if (shown !is HomeState.Ready) _state.value = HomeState.Loading
        _state.value = try {
            sources.withSession {
                val guest = isGuest()
                coroutineScope {
                    // the card is read alongside config and profile, not after them (R2-05 (4))
                    val card = if (guest) null else async { dailyCard(gen) }
                    val config = config()
                    val profile = profile()
                    HomeState.Ready(progressFor(profile, config.levels, monthlyLevel(config.rules, profile.monthStart)), guest, profile.nickname, card?.await() ?: DailyCardState.Locked, isNewPlayer(profile, config.rules))
                }
            }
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
        val gen = generation
        val card = dailyCard(gen)
        val now = _state.value
        // a full load started meanwhile (account change, quiet reload) owns the card: this read is dropped
        if (gen == generation && now is HomeState.Ready && !now.isGuest) _state.value = now.copy(daily = card)
    }

    /** The card's "Tentar de novo": progress while reading; a tap while it is not [DailyCardState.Failed] does nothing. */
    suspend fun retryDaily() {
        val shown = _state.value
        if (shown !is HomeState.Ready || shown.isGuest || shown.daily != DailyCardState.Failed) return
        _state.value = shown.copy(daily = DailyCardState.Loading)
        refreshDaily()
    }

    /** Bumped by every [load]: a card read for an older load never lands on a newer one (R2-05 (3)). */
    private var generation = 0
    private val dailyLock = Mutex()
    private var readsDone = 0
    private var lastRead: CardRead? = null

    private data class CardRead(val gen: Int, val language: String, val card: DailyCardState)

    /**
     * One `daily_status` for callers that arrive together (back on Home: quiet reload + ON_RESUME, R2-05 (2)):
     * a caller that waited while another read of the same [gen] finished reuses its result, if it was asked in the same language.
     * A failure never fails Home (Review Focus 1): the card offers a retry instead.
     */
    private suspend fun dailyCard(gen: Int): DailyCardState {
        val seen = readsDone
        val language = sources.language()
        return dailyLock.withLock {
            val last = lastRead
            if (readsDone != seen && last != null && last.gen == gen && last.language == language) return@withLock last.card
            val card = try {
                sources.dailyStatus().also { ForcaLog.event("daily", it.state) }.toCard()
            } catch (t: Throwable) {
                classify(t) // rethrows cancellation
                DailyCardState.Failed
            }
            readsDone++
            lastRead = CardRead(gen, language, card)
            card
        }
    }
}

/**
 * Progress shown for a profile. The db's level is authoritative; when it disagrees with the
 * thresholds (config changed), the bar is computed inside the profile's own level band.
 */
fun progressFor(profile: Profile, levels: List<LevelConfig>, monthly: Boolean = false): LevelProgress {
    val points = if (monthly) profile.monthPoints else profile.totalPoints
    return bandProgress(profile.level, points, levels).copy(monthly = monthly, total = profile.totalPoints)
}

private fun bandProgress(level: Int, points: Int, levels: List<LevelConfig>): LevelProgress {
    val byThreshold = levelProgress(points, levels)
    if (byThreshold.level == level || levels.isEmpty()) return byThreshold
    val sorted = levels.sortedBy { it.minPoints }
    val current = sorted.firstOrNull { it.level == level } ?: return byThreshold.copy(level = level)
    val next = sorted.firstOrNull { it.minPoints > current.minPoints }
        ?: return LevelProgress(level, points, null, null, 0, 1f)
    val span = (next.minPoints - current.minPoints).coerceAtLeast(1)
    return LevelProgress(
        level = level,
        points = points,
        nextLevel = next.level,
        nextMinPoints = next.minPoints,
        missing = (next.minPoints - points).coerceAtLeast(0),
        fraction = ((points - current.minPoints).toFloat() / span).coerceIn(0f, 1f),
    )
}
