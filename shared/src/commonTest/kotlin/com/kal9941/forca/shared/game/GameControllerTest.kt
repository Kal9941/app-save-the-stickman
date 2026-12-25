package com.kal9941.forca.shared.game

import com.kal9941.forca.shared.auth.SessionState
import com.kal9941.forca.shared.config.ConfigFixtures
import com.kal9941.forca.shared.config.ConfigJson
import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.captureLog
import com.kal9941.forca.shared.home.AppSources
import com.kal9941.forca.shared.practice.PracticeDeck
import com.kal9941.forca.shared.practice.PracticePack
import com.kal9941.forca.shared.practice.PracticeSource
import com.kal9941.forca.shared.practice.PracticeWord
import com.kal9941.forca.shared.settings.MemoryStore
import com.kal9941.forca.shared.profile.Profile
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameControllerTest {
    private fun state(json: String) = ConfigJson.decodeFromString(GameState.serializer(), json)

    private object Sources : AppSources {
        override suspend fun ensureSession() = SessionState.Ready
        override suspend fun invalidateSession(generation: Int) = Unit
        override suspend fun config() = ConfigFixtures.config
        override suspend fun profile() = Profile(140, 2)
    }

    /** Scripted game source: each call pops the next answer (a GameState or a Throwable). */
    private class FakeGames(start: Any) : GameSource {
        val startAnswers = ArrayDeque(listOf(start))
        val guessAnswers = ArrayDeque<Any>()
        val hintAnswers = ArrayDeque<Any>()
        val getAnswers = ArrayDeque<Any>()
        val guesses = mutableListOf<Char>()
        var starts = 0; var hints = 0; var gets = 0
        var gate: CompletableDeferred<Unit>? = null

        private fun pop(q: ArrayDeque<Any>): GameState = when (val a = q.removeFirst()) {
            is Throwable -> throw a
            else -> a as GameState
        }
        override suspend fun start(): GameState { starts++; return pop(startAnswers) }
        override suspend fun guess(gameId: Long, letter: Char): GameState { guesses += letter; gate?.await(); return pop(guessAnswers) }
        override suspend fun hint(gameId: Long): GameState { hints++; return pop(hintAnswers) }
        override suspend fun get(gameId: Long): GameState { gets++; return pop(getAnswers) }
    }

    private suspend fun TestScope.started(games: FakeGames): GameController =
        GameController(Sources, games, retryDelayMs = 300).also { it.start() }

    private val inProgress get() = state(GameFixtures.inProgress())

    /** Fails the test if anything touches the session or the profile (offline practice must not). */
    private object NoNetwork : AppSources {
        override suspend fun ensureSession(): SessionState = error("no session offline")
        override suspend fun invalidateSession(generation: Int) = error("no session offline")
        override suspend fun config() = error("no config offline")
        override suspend fun profile(): Profile = error("no profile offline")
    }

    private fun practiceSource() = PracticeSource(
        PracticeDeck(
            PracticePack(1, listOf(PracticeWord("Animal", "GATO", Difficulty.Easy, listOf("a", "b", "c")))),
            MemoryStore(),
        ),
    )

    @Test
    fun offlineStartNeverTouchesTheSession() = runTest {
        val c = GameController(NoNetwork, practiceSource(), offline = true).also { it.start() }
        assertEquals("____", c.state.value.game?.masked)
        assertNull(c.state.value.profile)
        assertFalse(c.state.value.loading)
        assertNull(c.events.tryReceive().getOrNull())
    }

    @Test
    fun freeHintSkipsTheDialog() = runTest {
        val c = GameController(NoNetwork, practiceSource(), offline = true).also { it.start() }
        assertEquals(HintRequest.Free, c.requestHint())
        c.confirmHint()
        assertEquals(listOf("a"), c.state.value.game?.hintsShown)
        assertFalse(c.state.value.hintDialog)
    }

    @Test
    fun secondFreeHintWithinASecondIsIgnored() = runTest {
        var now = 0L
        val c = GameController(NoNetwork, practiceSource(), offline = true, clock = { now }).also { it.start() }
        assertEquals(HintRequest.Free, c.requestHint()); c.confirmHint()
        now = 400
        assertEquals(HintRequest.Refused, c.requestHint()) // an accidental double tap
        now = 1_100
        assertEquals(HintRequest.Free, c.requestHint()); c.confirmHint()
        assertEquals(listOf("a", "b"), c.state.value.game?.hintsShown)
    }

    @Test
    fun paidHintStillAsks() = runTest {
        val c = started(FakeGames(inProgress))
        assertEquals(HintRequest.Ask, c.requestHint())
        assertTrue(c.state.value.hintDialog)
    }

    @Test
    fun refusedHintIsNotFree() = runTest {
        // a paid hint refused (a letter in flight) must not read as "free": the caller would confirm it unasked
        val games = FakeGames(inProgress).apply { gate = CompletableDeferred(); guessAnswers += inProgress }
        val c = started(games)
        launch { c.guess('B') }
        runCurrent()
        assertEquals(HintRequest.Refused, c.requestHint())
        games.gate!!.complete(Unit)
    }

    @Test
    fun startShowsGameAndProfile() = runTest {
        val c = started(FakeGames(inProgress))
        assertEquals(7L, c.state.value.game?.gameId)
        assertEquals(Profile(140, 2), c.state.value.profile)
        assertFalse(c.state.value.loading)
        assertNull(c.events.tryReceive().getOrNull())
    }

    @Test
    fun resumedEmitsResumed() = runTest {
        val c = started(FakeGames(state(GameFixtures.inProgress(resumed = true))))
        assertEquals(GameEvent.Resumed, c.events.tryReceive().getOrNull())
    }

    @Test
    fun noWordEmitsNoWord() = runTest {
        val c = started(FakeGames(AppError.Contract("JF008")))
        assertEquals(GameEvent.NoWord, c.events.tryReceive().getOrNull())
        assertNull(c.state.value.game)
        assertFalse(c.state.value.loading)
    }

    @Test
    fun unknownLanguageFailsTheStart() = runTest {
        val c = started(FakeGames(AppError.Contract("JF026")))
        assertEquals(GameEvent.Failed(GameAction.Start), c.events.tryReceive().getOrNull())
        assertFalse(c.state.value.loading)
    }

    @Test // the language and nothing about the word: the suite and the logs read this line
    fun startLogsTheLanguageOfTheGame() = runTest {
        val lines = captureLog { started(FakeGames(inProgress.copy(language = "es"))) }
        assertEquals(listOf("event game language es"), lines.filter { it.startsWith("event game") })
    }

    @Test
    fun secondTapWhilePendingIsIgnored() = runTest {
        val games = FakeGames(inProgress).apply { gate = CompletableDeferred(); guessAnswers += inProgress }
        val c = started(games)
        launch { c.guess('B') }
        runCurrent()
        c.guess('C')
        assertEquals(listOf('B'), games.guesses)
        val keys = keyStates(c.state.value)
        assertEquals(KeyState.Pending, keys['B'])
        assertEquals(KeyState.Disabled, keys['C'])
        games.gate!!.complete(Unit)
    }

    @Test
    fun triedOrInvalidLetterIsIgnored() = runTest {
        val games = FakeGames(inProgress).apply { guessAnswers += inProgress }
        val c = started(games)
        c.guess('M'); c.guess('1')
        assertTrue(games.guesses.isEmpty())
        c.guess('b')
        assertEquals(listOf('B'), games.guesses)
    }

    @Test
    fun finishedEmitsFinished() = runTest {
        val won = state(GameFixtures.won)
        val c = started(FakeGames(inProgress).apply { guessAnswers += won })
        c.guess('C')
        assertEquals(GameEvent.Finished(won), c.events.tryReceive().getOrNull())
        assertNull(c.state.value.pendingLetter)
    }

    @Test
    fun tooFastRetriesOnceQuietly() = runTest {
        val games = FakeGames(inProgress).apply { guessAnswers += AppError.Contract("JF007"); guessAnswers += inProgress }
        val c = started(games)
        c.guess('B')
        assertEquals(2, games.guesses.size)
        assertNull(c.events.tryReceive().getOrNull())

        games.guessAnswers += AppError.Contract("JF007"); games.guessAnswers += AppError.Contract("JF007")
        c.guess('C')
        assertEquals(GameEvent.Failed(GameAction.Guess), c.events.tryReceive().getOrNull())
    }

    @Test
    fun lostGuessRecoversWithGetGame() = runTest {
        val after = state(GameFixtures.inProgress(hintsAvailable = 1))
        val games = FakeGames(inProgress).apply { guessAnswers += AppError.Contract("JF005"); getAnswers += after }
        val c = started(games)
        c.guess('B')
        assertEquals(1, games.gets)
        assertEquals(after, c.state.value.game)
        assertNull(c.events.tryReceive().getOrNull())
    }

    @Test
    fun offlineGuessClearsPendingAndEmitsOffline() = runTest {
        val c = started(FakeGames(inProgress).apply { guessAnswers += AppError.Offline })
        c.guess('B')
        assertNull(c.state.value.pendingLetter)
        assertEquals(GameEvent.Offline, c.events.tryReceive().getOrNull())
    }

    @Test
    fun hintDialogOnlyWhenAvailable() = runTest {
        val none = started(FakeGames(state(GameFixtures.inProgress(hintsAvailable = 0))))
        none.requestHint()
        assertFalse(none.state.value.hintDialog)
        val some = started(FakeGames(inProgress))
        some.requestHint()
        assertTrue(some.state.value.hintDialog)
    }

    @Test
    fun confirmHintAppendsHint() = runTest {
        val two = state(GameFixtures.inProgress(hintsAvailable = 1, hints = """["a","b"]"""))
        val c = started(FakeGames(inProgress).apply { hintAnswers += two })
        c.requestHint(); c.confirmHint()
        assertEquals(2, c.state.value.game?.hintsShown?.size)
        assertFalse(c.state.value.hintDialog)
        assertFalse(c.state.value.pendingHint)
    }

    @Test
    fun noHintLeftRefreshesAndFails() = runTest {
        val games = FakeGames(inProgress).apply { hintAnswers += AppError.Contract("JF006"); getAnswers += inProgress }
        val c = started(games)
        c.requestHint(); c.confirmHint()
        assertEquals(1, games.gets)
        assertEquals(GameEvent.Failed(GameAction.Hint), c.events.tryReceive().getOrNull())
    }

    @Test
    fun startAfterFailedStartRetries() = runTest {
        val games = FakeGames(AppError.Contract("JF001")).apply { startAnswers += inProgress }
        val c = started(games)
        assertEquals(GameEvent.Failed(GameAction.Start), c.events.tryReceive().getOrNull())
        c.start()
        assertEquals(2, games.starts)
        assertEquals(7L, c.state.value.game?.gameId)
    }

    @Test // final review I2: a lost session or foreign game id must not loop the letter error
    fun expiredSessionOnGuessRestartsGame() = runTest {
        val fresh = state(GameFixtures.inProgress(resumed = true))
        val games = FakeGames(inProgress).apply { guessAnswers += AppError.Unauthorized; startAnswers += fresh }
        val c = started(games)
        c.guess('B')
        assertEquals(2, games.starts)
        assertEquals(fresh, c.state.value.game)
        assertNull(c.state.value.pendingLetter)
    }

    @Test
    fun notFoundOnHintRestartsGame() = runTest {
        val games = FakeGames(inProgress).apply { hintAnswers += AppError.Contract("JF002"); startAnswers += inProgress }
        val c = started(games)
        c.requestHint(); c.confirmHint()
        assertEquals(2, games.starts)
        assertFalse(c.state.value.pendingHint)
    }

    /** Daily side of [DailyGameSource]: counts `start_daily` calls. */
    private class FakeDaily(private val answer: Any) : com.kal9941.forca.shared.daily.DailySource {
        var starts = 0
        override suspend fun start(): GameState { starts++; return (answer as? Throwable)?.let { throw it } ?: answer as GameState }
        override suspend fun status() = error("not used")
    }

    @Test
    fun dailyStartUsesStartDaily() = runTest {
        val games = FakeGames(inProgress)
        val daily = FakeDaily(state(GameFixtures.dailyInProgress()))
        val c = GameController(Sources, com.kal9941.forca.shared.daily.DailyGameSource(games, daily)).also { it.start() }
        assertEquals(1, daily.starts)
        assertEquals(0, games.starts)
        assertTrue(c.state.value.game!!.isDaily)
    }

    @Test
    fun guessOnExpiredDailyEmitsDailyExpired() = runTest {
        val games = FakeGames(state(GameFixtures.dailyInProgress())).apply { guessAnswers += AppError.Contract("JF011") }
        val c = started(games)
        c.guess('L')
        assertEquals(GameEvent.DailyExpired, c.events.tryReceive().getOrNull())
        assertEquals(0, games.gets)
        assertNull(c.state.value.pendingLetter)
        assertNull(c.events.tryReceive().getOrNull())
    }

    @Test
    fun hintOnExpiredDailyEmitsDailyExpired() = runTest {
        val games = FakeGames(state(GameFixtures.dailyInProgress())).apply { hintAnswers += AppError.Contract("JF011") }
        val c = started(games)
        c.requestHint()
        c.confirmHint()
        assertEquals(GameEvent.DailyExpired, c.events.tryReceive().getOrNull())
        assertEquals(0, games.gets)
        assertFalse(c.state.value.pendingHint)
    }

    @Test
    fun startAsGuestEmitsLoginRequired() = runTest {
        val c = started(FakeGames(AppError.Contract("JF015")))
        assertEquals(GameEvent.LoginRequired, c.events.tryReceive().getOrNull())
        assertNull(c.state.value.game)
    }

    @Test
    fun finishedDailyOnStartEmitsFinished() = runTest {
        // R2-05 (1): today's finished daily goes to its Result without drawing the finished board
        val done = state(GameFixtures.dailyWon)
        val c = started(FakeGames(done))
        assertNull(c.state.value.game)
        assertEquals(GameEvent.Finished(done), c.events.tryReceive().getOrNull())
    }

    @Test
    fun movesAfterDailyExpiredAreIgnored() = runTest {
        val games = FakeGames(state(GameFixtures.dailyInProgress())).apply { guessAnswers += AppError.Contract("JF011") }
        val c = started(games)
        c.guess('L')
        assertEquals(GameEvent.DailyExpired, c.events.tryReceive().getOrNull())
        c.guess('Z') // a fast second tap during the exit animation: no call, no second event (no double pop)
        c.requestHint()
        assertEquals(listOf('L'), games.guesses)
        assertFalse(c.state.value.hintDialog)
        assertNull(c.events.tryReceive().getOrNull())
    }
}
