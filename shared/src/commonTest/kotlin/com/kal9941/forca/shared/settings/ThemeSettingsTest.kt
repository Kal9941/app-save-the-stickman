package com.kal9941.forca.shared.settings

import com.kal9941.forca.shared.core.captureLog
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class MemoryStore(val values: MutableMap<String, Boolean> = mutableMapOf()) : SettingsStore {
    override fun getBoolean(key: String, default: Boolean) = values[key] ?: default
    override fun putBoolean(key: String, value: Boolean) { values[key] = value }
}

class ThemeSettingsTest {
    @Test
    fun darkModeIsOffByDefault() {
        assertFalse(ThemeSettings(MemoryStore()).darkMode.value)
    }

    @Test
    fun choiceIsSavedAndPublished() {
        val store = MemoryStore()
        val theme = ThemeSettings(store)
        theme.setDarkMode(true)
        assertTrue(theme.darkMode.value)
        assertEquals(true, store.values[DARK_MODE_KEY])
    }

    @Test
    fun savedChoiceIsReadOnStart() {
        assertTrue(ThemeSettings(MemoryStore(mutableMapOf(DARK_MODE_KEY to true))).darkMode.value)
    }

    @Test
    fun choiceIsLogged() = runTest {
        val lines = captureLog { ThemeSettings(MemoryStore()).setDarkMode(true) }
        assertEquals(listOf("event settings dark_mode on"), lines)
    }
}
