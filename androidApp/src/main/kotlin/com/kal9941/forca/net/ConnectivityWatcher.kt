package com.kal9941.forca.net

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Whether the device has a validated internet connection, kept current by the default-network callback.
 * Offline practice reads it on its Result to offer scored play again (R3-01); it never interrupts a word.
 */
class ConnectivityWatcher(context: Context) {
    private val manager = context.getSystemService(ConnectivityManager::class.java)
    private val _online = MutableStateFlow(validated(manager.getNetworkCapabilities(manager.activeNetwork)))
    val online: StateFlow<Boolean> = _online.asStateFlow()

    init {
        manager.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) { _online.value = validated(caps) }
            override fun onLost(network: Network) { _online.value = false }
        })
    }

    private fun validated(caps: NetworkCapabilities?) =
        caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
}
