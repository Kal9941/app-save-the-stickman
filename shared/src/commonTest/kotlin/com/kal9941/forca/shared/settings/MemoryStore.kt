package com.kal9941.forca.shared.settings

/** In-memory [SettingsStore] for tests. */
class MemoryStore(
    val values: MutableMap<String, Boolean> = mutableMapOf(),
    val strings: MutableMap<String, String> = mutableMapOf(),
) : SettingsStore {
    override fun getBoolean(key: String, default: Boolean) = values[key] ?: default
    override fun putBoolean(key: String, value: Boolean) { values[key] = value }
    override fun getString(key: String, default: String?) = strings[key] ?: default
    override fun putString(key: String, value: String) { strings[key] = value }
}
