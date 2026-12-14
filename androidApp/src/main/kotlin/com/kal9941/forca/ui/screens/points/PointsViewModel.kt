package com.kal9941.forca.ui.screens.points

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kal9941.forca.AppContainer
import com.kal9941.forca.shared.home.LoadEvent
import com.kal9941.forca.shared.home.RepositoryAppSources
import com.kal9941.forca.shared.points.PointsLoader
import com.kal9941.forca.shared.points.PointsState
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Thin wrapper over [PointsLoader] (session guaranteed there, also after process death). */
class PointsViewModel(private val container: AppContainer) : ViewModel() {
    private val loader = PointsLoader(RepositoryAppSources(container.session, container.config, container.profile))
    val state: StateFlow<PointsState> = loader.state
    val events: ReceiveChannel<LoadEvent> = loader.events

    init { reload() }

    fun reload() {
        viewModelScope.launch { loader.load() }
    }
}
