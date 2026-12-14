package com.kal9941.forca.shared.settings

import com.kal9941.forca.shared.core.ForcaLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Device-local key/value storage (SharedPreferences on Android); a seam for tests. */
interface SettingsStore {
    fun getBoolean(key: String, default: Boolean): Boolean
    fun putBoolean(key: String, value: Boolean)
    fun getString(key: String, default: String?): String?
    fun putString(key: String, value: String)
}

const val DARK_MODE_KEY = "dark_mode"

/** "Modo escuro" in Settings: off by default, saved on the device, the app theme follows it. */
class ThemeSettings(private val store: SettingsStore) {
    private val _darkMode = MutableStateFlow(store.getBoolean(DARK_MODE_KEY, false))
    val darkMode: StateFlow<Boolean> = _darkMode.asStateFlow()

    fun setDarkMode(on: Boolean) {
        store.putBoolean(DARK_MODE_KEY, on)
        _darkMode.value = on
        ForcaLog.event("settings", "dark_mode", if (on) "on" else "off")
    }
}
