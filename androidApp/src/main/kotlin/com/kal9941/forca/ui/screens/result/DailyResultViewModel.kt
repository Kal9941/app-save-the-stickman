package com.kal9941.forca.ui.screens.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kal9941.forca.AppContainer
import com.kal9941.forca.shared.core.classify
import com.kal9941.forca.shared.daily.DailyPlace
import com.kal9941.forca.shared.daily.DailyStatus
import com.kal9941.forca.shared.daily.Streak
import com.kal9941.forca.shared.daily.dailyPlace
import com.kal9941.forca.shared.daily.dailyStreak
import com.kal9941.forca.shared.game.GameState
import com.kal9941.forca.ui.screens.nickname.NicknameFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Today's position for the daily Result (artboard 16), read from `daily_status` (the finished game has none).
 * A win without a nickname opens the nickname dialog once on arrival (spec §6.4 b); saving re-reads the place.
 * [dailyPlace] decides with [game]: a failed read, or a read after 00:00 BRT (the new day), still shows
 * "Você não pontuou hoje" for a lost game; a won game whose day turned shows no position card.
 */
class DailyResultViewModel(private val container: AppContainer, private val game: GameState) : ViewModel() {
    private val _place = MutableStateFlow<DailyPlace?>(null)
    val place: StateFlow<DailyPlace?> = _place.asStateFlow()

    /** R4-01: the streak and next milestone from the same read ([dailyStreak]). */
    private val _streak = MutableStateFlow<Streak?>(null)
    val streak: StateFlow<Streak?> = _streak.asStateFlow()

    val nickname = NicknameFlow(viewModelScope, container.nicknames) { load(askNickname = false) }

    init {
        // the first finished daily: the next Home asks for the notification permission once (R5-02)
        container.reminder.markDailyFinished()
        viewModelScope.launch { load(askNickname = true) }
    }

    private suspend fun load(askNickname: Boolean) {
        val status: DailyStatus? = try {
            container.daily.status()
        } catch (t: Throwable) {
            classify(t) // rethrows cancellation
            null
        }
        _place.value = dailyPlace(status, game)
        _streak.value = dailyStreak(status, game)
        if (askNickname && _place.value == DailyPlace.NeedsNickname) nickname.open(null)
    }
}
