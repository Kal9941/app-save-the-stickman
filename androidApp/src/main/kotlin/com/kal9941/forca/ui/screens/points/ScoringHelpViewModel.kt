package com.kal9941.forca.ui.screens.points

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kal9941.forca.AppContainer
import com.kal9941.forca.shared.config.GameConfig
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.core.classify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface HelpState {
    data object Loading : HelpState
    data class Ready(val config: GameConfig) : HelpState
    data object Failed : HelpState
}

/** Reads the config Points already cached (instant); after process death it loads it again (R5-04). */
class ScoringHelpViewModel(private val container: AppContainer) : ViewModel() {
    private val _state = MutableStateFlow<HelpState>(HelpState.Loading)
    val state: StateFlow<HelpState> = _state

    init { load() }

    fun load() {
        _state.value = HelpState.Loading
        viewModelScope.launch {
            _state.value = try {
                HelpState.Ready(container.config.load())
            } catch (t: Throwable) {
                ForcaLog.event("help", "load_failed", classify(t).message ?: "?") // rethrows cancellation
                HelpState.Failed
            }
        }
    }
}
