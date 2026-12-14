package com.kal9941.forca.shared.core

import android.util.Log

actual fun platformLog(line: String, warn: Boolean) {
    // Host unit tests run without the Android runtime; logging must never break them.
    runCatching { if (warn) Log.w("Forca", line) else Log.i("Forca", line) }
}
