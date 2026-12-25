package com.kal9941.forca.shared.guide

import com.kal9941.forca.shared.settings.SettingsStore

const val GUIDE_SEEN_KEY = "guide_seen"

/** Whether the guided first game was finished or skipped on this device (D-67). */
class GuideSeen(private val store: SettingsStore) {
    val seen: Boolean get() = store.getBoolean(GUIDE_SEEN_KEY, false)

    fun set(seen: Boolean) = store.putBoolean(GUIDE_SEEN_KEY, seen)
}
