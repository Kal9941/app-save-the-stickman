package com.kal9941.forca.shared.core

import kotlin.time.TimeSource

/**
 * Runs one Supabase call, logs it ([ForcaLog]) and turns any failure into an [AppError].
 * Cancellation passes through untouched.
 */
suspend fun <T> timed(op: String, name: String, block: suspend () -> T): T {
    val start = TimeSource.Monotonic.markNow()
    try {
        val result = block()
        ForcaLog.call(op, name, "200", start.elapsedNow().inWholeMilliseconds)
        return result
    } catch (t: Throwable) {
        val error = classify(t) // rethrows CancellationException
        ForcaLog.call(op, name, error.message ?: "error", start.elapsedNow().inWholeMilliseconds)
        throw error
    }
}
