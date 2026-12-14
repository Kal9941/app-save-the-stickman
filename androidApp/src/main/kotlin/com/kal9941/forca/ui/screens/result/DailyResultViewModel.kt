package com.kal9941.forca.ui.screens.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kal9941.forca.AppContainer
import com.kal9941.forca.shared.core.classify
import com.kal9941.forca.shared.daily.DailyPlace
import com.kal9941.forca.shared.daily.place
import com.kal9941.forca.ui.screens.nickname.NicknameFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Today's position for the daily Result (artboard 16), read from `daily_status` (the finished game has none).
 * A win without a nickname opens the nickname dialog once on arrival (spec §6.4 b); saving re-reads the place.
 * A failed read leaves [place] null: the position card is simply not shown.
 */
class DailyResultViewModel(private val container: AppContainer) : ViewModel() {
    private val _place = MutableStateFlow<DailyPlace?>(null)
    val place: StateFlow<DailyPlace?> = _place.asStateFlow()

    val nickname = NicknameFlow(viewModelScope, container.nicknames) { load(askNickname = false) }

    init { viewModelScope.launch { load(askNickname = true) } }

    private suspend fun load(askNickname: Boolean) {
        _place.value = try {
            container.daily.status().place()
        } catch (t: Throwable) {
            classify(t) // rethrows cancellation
            null
        }
        if (askNickname && _place.value == DailyPlace.NeedsNickname) nickname.open(null)
    }
}
