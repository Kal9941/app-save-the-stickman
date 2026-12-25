package com.kal9941.forca.shared.game

import kotlin.time.TimeSource
import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.core.classify
import com.kal9941.forca.shared.home.AppSources
import com.kal9941.forca.shared.home.withSession
import com.kal9941.forca.shared.profile.Profile
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** What the Game screen renders: the server's state plus client-only view state (spec §6.2). */
data class GameViewState(
    val game: GameState? = null,
    val profile: Profile? = null,
    val pendingLetter: Char? = null,
    val pendingHint: Boolean = false,
    val hintDialog: Boolean = false,
    val loading: Boolean = true,
    /** The daily game's day ended (`JF011`): terminal, every further move is ignored until the screen leaves. */
    val expired: Boolean = false,
)

enum class GameAction { Start, Guess, Hint }

/** What a hint tap means: ask before spending, take a free one at once, or nothing (guarded). */
enum class HintRequest { Ask, Free, Refused }

/** One-shot outcomes for navigation and notices. */
sealed interface GameEvent {
    data object Resumed : GameEvent
    data object Offline : GameEvent
    data object NoWord : GameEvent

    /** The daily game belongs to a past BRT day (`JF011`): it counts as lost, back to Home. */
    data object DailyExpired : GameEvent

    /** A guest reached a login-only game (`JF015`, e.g. signed out elsewhere): back to Home. */
    data object LoginRequired : GameEvent
    data class Failed(val action: GameAction) : GameEvent
    data class Finished(val game: GameState) : GameEvent
}

/**
 * Drives one game: one request in flight at a time (spec §6.3), a quiet retry on `JF007`, recovery
 * with `get_game` when a response was lost (`JF005`/`JF003`, B-002), events for everything the UI reacts to.
 */
private val RESTART = setOf(GameError.NotAuthenticated, GameError.NotFound)

private const val FREE_HINT_GUARD_MS = 1_000L
private val EPOCH = TimeSource.Monotonic.markNow()

class GameController(
    private val sources: AppSources,
    private val games: GameSource,
    private val retryDelayMs: Long = 300,
    /** Offline practice (R3-01): start without session or profile; nothing here reaches the network. */
    private val offline: Boolean = false,
    /** Monotonic millis; only the free-hint double-tap guard reads it. */
    private val clock: () -> Long = { EPOCH.elapsedNow().inWholeMilliseconds },
) {
    private var lastFreeHintAt: Long? = null

    private val _state = MutableStateFlow(GameViewState())
    val state: StateFlow<GameViewState> = _state.asStateFlow()

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events: ReceiveChannel<GameEvent> = _events

    suspend fun start() {
        _state.update { it.copy(loading = true) }
        try {
            val (profile, game) = if (offline) null to games.start() else sources.withSession { profile() to games.start() }
            ForcaLog.event("game", "language", game.language)
            // `start_daily` returns today's finished game as is (one attempt per day): straight to its result,
            // without drawing the finished board meanwhile (the screen keeps its loading state)
            if (game.finished) {
                _state.update { GameViewState(profile = profile, loading = true) }
                _events.trySend(GameEvent.Finished(game))
                return
            }
            _state.update { GameViewState(game = game, profile = profile, loading = false) }
            if (game.resumed) _events.trySend(GameEvent.Resumed)
        } catch (t: Throwable) {
            val error = classify(t) // rethrows cancellation
            _state.update { it.copy(loading = false) }
            _events.trySend(
                when {
                    error == AppError.Offline -> GameEvent.Offline
                    error.gameError() == GameError.NoWord -> GameEvent.NoWord
                    error.gameError() == GameError.LoginRequired -> GameEvent.LoginRequired
                    else -> GameEvent.Failed(GameAction.Start)
                }
            )
        }
    }

    suspend fun guess(key: Char) {
        val letter = key.uppercaseChar()
        val view = _state.value
        val game = view.game ?: return
        if (game.finished || view.expired || view.pendingLetter != null || view.pendingHint) return
        if (letter !in 'A'..'Z' || game.guessedLetters.any { it.letter == letter.toString() }) return
        _state.value = view.copy(pendingLetter = letter) // before any suspension: a second tap sees it
        val next = act(game.gameId, GameAction.Guess) { games.guess(game.gameId, letter) }
        _state.update { it.copy(pendingLetter = null, game = next ?: it.game) }
        if (next != null && next.finished) _events.trySend(GameEvent.Finished(next))
    }

    /**
     * Opens the hint confirmation. [HintRequest.Free] (practice, `hintCost` 0): the caller confirms at once,
     * no dialog is shown; only then may it call [confirmHint] without the player's confirmation.
     */
    fun requestHint(): HintRequest {
        val view = _state.value
        val game = view.game ?: return HintRequest.Refused
        if (game.finished || view.expired || game.hintsAvailable <= 0 || view.pendingLetter != null || view.pendingHint) {
            return HintRequest.Refused
        }
        if (game.hintCost > 0) {
            _state.value = view.copy(hintDialog = true)
            return HintRequest.Ask
        }
        // a free hint has no dialog to absorb an accidental double tap: ignore taps for a second after one
        val now = clock()
        lastFreeHintAt?.let { if (now - it < FREE_HINT_GUARD_MS) return HintRequest.Refused }
        lastFreeHintAt = now
        _state.value = view.copy(hintDialog = true)
        return HintRequest.Free
    }

    fun dismissHint() = _state.update { it.copy(hintDialog = false) }

    suspend fun confirmHint() {
        val view = _state.value
        val game = view.game
        if (game == null || !view.hintDialog) return
        _state.value = view.copy(hintDialog = false, pendingHint = true)
        val next = act(game.gameId, GameAction.Hint) { games.hint(game.gameId) }
        _state.update { it.copy(pendingHint = false, game = next ?: it.game) }
        if (next != null && next.finished) _events.trySend(GameEvent.Finished(next))
    }

    /** Runs [call] with one quiet retry on `JF007`; returns the new state, or null after emitting the failure. */
    private suspend fun act(gameId: Long, action: GameAction, call: suspend () -> GameState): GameState? {
        val first = attempt(call)
        if (first is GameState) return first
        var error = first as AppError
        if (error.gameError() == GameError.TooFast) {
            delay(retryDelayMs)
            val second = attempt(call)
            if (second is GameState) return second
            error = second as AppError
            if (error.gameError() == GameError.TooFast) return fail(action)
        }
        if (error == AppError.Offline) { _events.trySend(GameEvent.Offline); return null }
        if (error.gameError() == GameError.DailyExpired) {
            _state.update { it.copy(expired = true) } // one event only: a second tap must not pop the screen twice
            _events.trySend(GameEvent.DailyExpired)
            return null
        }
        if (error == AppError.Unauthorized || error.gameError() in RESTART) {
            // session lost or the game is not the caller's: start/resume through withSession instead of looping the error
            start()
            return null
        }
        return when (error.gameError()) {
            GameError.AlreadyTried, GameError.Finished -> recover(gameId, action)
            GameError.NoHintLeft -> recover(gameId, action).also { _events.trySend(GameEvent.Failed(action)) }
            else -> fail(action)
        }
    }

    /** A response was lost or the state moved on: read the game as the server has it. */
    private suspend fun recover(gameId: Long, action: GameAction): GameState? {
        val read = attempt { games.get(gameId) }
        if (read is GameState) return read
        return if (read == AppError.Offline) { _events.trySend(GameEvent.Offline); null } else fail(action)
    }

    private fun fail(action: GameAction): GameState? { _events.trySend(GameEvent.Failed(action)); return null }

    private suspend fun attempt(call: suspend () -> GameState): Any = try {
        call()
    } catch (t: Throwable) {
        classify(t) // rethrows cancellation
    }
}
