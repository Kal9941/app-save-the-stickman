package com.kal9941.forca.shared.core

import android.util.Log

actual object ForcaLog {
    actual fun call(op: String, name: String, status: String, ms: Long) {
        // Host unit tests run without the Android runtime; logging must never break them.
        runCatching { Log.i("Forca", "$op $name -> $status ($ms ms)") }
    }
}
