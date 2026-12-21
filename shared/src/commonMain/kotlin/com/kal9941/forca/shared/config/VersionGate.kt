package com.kal9941.forca.shared.config

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.core.classify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.concurrent.Volatile

/**
 * Forced update (R6-06, D-37/D-48): [blocked] while the [installed] `versionCode` is below the server's
 * minimum. A failed read (offline, server error) changes nothing, so the app opens normally.
 */
class VersionGate(private val installed: Int, private val minimum: suspend () -> Int) {
    private val _blocked = MutableStateFlow(false)
    val blocked: StateFlow<Boolean> = _blocked.asStateFlow()

    /** `qa_min_version` launch extra (dev only): stands in for the server's minimum. */
    @Volatile var qaMinimum: Int? = null

    suspend fun check() {
        val required = try {
            qaMinimum ?: minimum()
        } catch (t: Throwable) {
            val error: AppError = classify(t) // rethrows CancellationException
            ForcaLog.event("app", "version_check_failed", error.message)
            return
        }
        val old = installed < required
        if (old && !_blocked.value) ForcaLog.event("app", "outdated", "$installed < $required")
        _blocked.value = old
    }
}
