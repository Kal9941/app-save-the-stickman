package com.kal9941.forca.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kal9941.forca.AppContainer
import com.kal9941.forca.shared.home.HomeLoader
import com.kal9941.forca.shared.home.HomeState
import com.kal9941.forca.shared.home.LoadEvent
import com.kal9941.forca.shared.home.RepositoryAppSources
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Thin: exposes [HomeLoader] state and one-shot events, forwards reloads; logic lives in `shared`. */
class HomeViewModel(container: AppContainer) : ViewModel() {
    private val loader = HomeLoader(RepositoryAppSources(container.session, container.config, container.profile))
    val state: StateFlow<HomeState> = loader.state
    val events: ReceiveChannel<LoadEvent> = loader.events

    init { reload() }

    fun reload() {
        viewModelScope.launch { loader.load() }
    }
}
