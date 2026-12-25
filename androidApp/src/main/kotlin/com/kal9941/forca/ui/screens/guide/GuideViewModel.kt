package com.kal9941.forca.ui.screens.guide

import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kal9941.forca.AppContainer
import com.kal9941.forca.auth.GoogleFlow
import com.kal9941.forca.shared.config.GameConfig
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.core.classify
import com.kal9941.forca.shared.guide.BonusOutcome
import com.kal9941.forca.shared.guide.GuideGame
import com.kal9941.forca.shared.guide.GuideStage
import com.kal9941.forca.shared.guide.GuideStep
import com.kal9941.forca.shared.guide.TapGate
import com.kal9941.forca.shared.guide.guideScript
import com.kal9941.forca.shared.guide.openingStage
import com.kal9941.forca.shared.guide.stageAfter
import com.kal9941.forca.shared.profile.Profile
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** [game] is null while the rules load; [bonus] while the server has not answered; [nudges] grows on a tap the step does not expect. */
data class GuideUi(
    val stage: GuideStage = GuideStage.Play,
    val game: GuideGame? = null,
    val config: GameConfig? = null,
    val profile: Profile? = null,
    val bonus: BonusOutcome? = null,
    val nudges: Int = 0,
)

/** The guided first game (R6-10): moves [GuideGame], claims the bonus and walks the screens after it. Never restored: it starts over, or ends if the word was solved. */
class GuideViewModel(private val container: AppContainer, private val saved: SavedStateHandle) : ViewModel() {
    private val _ui = MutableStateFlow(GuideUi(stage = openingStage(saved[WON] ?: false)))
    val ui: StateFlow<GuideUi> = _ui.asStateFlow()

    private val taps = TapGate(nowMs = SystemClock::elapsedRealtime)

    private val _loadFailed = Channel<Unit>(Channel.BUFFERED)
    /** The rules could not be read: the guide cannot open. */
    val loadFailed: ReceiveChannel<Unit> = _loadFailed

    val google = GoogleFlow(viewModelScope, container.account) {
        container.lastResult = null
        container.syncReminder()
        container.bonus.claim() // another account may not have it yet; harmless when it does
        next(GuideStage.SignIn)
    }

    init {
        viewModelScope.launch {
            try {
                val config = container.config.load()
                val game = GuideGame(guideScript(container.playLanguage().tag), config.rules.maxErrors, config.rules.hintCost)
                _ui.update { it.copy(game = game, config = config) }
                logStep(game)
            } catch (t: Throwable) {
                classify(t) // rethrows cancellation
                _loadFailed.trySend(Unit)
            }
        }
        // only the header's level and points: the guide goes on without them
        viewModelScope.launch {
            try {
                val profile = container.profile.mine()
                _ui.update { it.copy(profile = profile) }
            } catch (t: Throwable) {
                classify(t)
            }
        }
    }

    fun start() = move { it.next() }
    fun guess(letter: Char) = move { it.guess(letter) }
    fun hint() = move { it.hint() }
    fun retry() = move { it.retry() }

    /** A touch on nothing in particular. */
    fun nudge() = _ui.update { if (it.game?.target != null && taps.open()) it.copy(nudges = it.nudges + 1) else it }

    private fun move(change: (GuideGame) -> GuideGame) {
        val ui = _ui.value
        val before = ui.game ?: return
        if (ui.stage != GuideStage.Play || !taps.open()) return
        val after = change(before)
        if (after == before) return nudge()
        _ui.update { it.copy(game = after) }
        if (after.step == before.step) return
        taps.changed()
        logStep(after)
        if (after.step == GuideStep.Won) win()
    }

    private fun win() {
        container.guide.set(true)
        saved[WON] = true
        ForcaLog.event("guide", "finished")
        _ui.update { it.copy(stage = GuideStage.Win) }
        claiming = viewModelScope.launch {
            val outcome = container.bonus.claim()
            _ui.update { it.copy(bonus = outcome) }
        }
    }

    private var claiming: Job? = null

    /** Back before the answer: the claim stays noted, so Home sends it again and tells the player. */
    fun leaveWin() { claiming?.cancel() }

    fun skip() {
        container.guide.set(true)
        ForcaLog.event("guide", "skipped")
    }

    /** Runs [action] unless the controls have just changed under the finger. */
    fun tap(action: () -> Unit) { if (taps.open()) action() }

    /** Leaves [from]; a second tap finds another stage on screen and does nothing. */
    fun next(from: GuideStage) {
        viewModelScope.launch {
            val guest = container.session.isGuest()
            if (_ui.value.stage != from) return@launch
            taps.changed()
            _ui.update {
                // a server that has just answered says more than the network state Android reports
                it.copy(stage = stageAfter(from, guest, online = it.bonus?.answered == true))
            }
        }
    }

    private fun logStep(game: GuideGame) {
        game.step.number?.let { ForcaLog.event("guide", "step", it.toString()) }
    }
}

private const val WON = "won"
