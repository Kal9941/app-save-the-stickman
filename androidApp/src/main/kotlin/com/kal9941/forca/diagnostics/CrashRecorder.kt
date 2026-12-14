package com.kal9941.forca.diagnostics

import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.core.causeChain
import java.io.File

/**
 * `crash A < B at Class.method(File.kt:N)`: the class chain and the first app frame, never the
 * message (it may carry server data, like the word).
 */
fun crashLine(e: Throwable): String {
    val frame = e.stackTrace.firstOrNull { it.className.startsWith("com.kal9941.forca") } ?: e.stackTrace.firstOrNull()
    val where = frame?.let { " at ${it.className.substringAfterLast('.')}.${it.methodName}(${it.fileName}:${it.lineNumber})" } ?: ""
    return "crash ${causeChain(e)}$where"
}

/**
 * Records an uncaught crash locally ([book], when present, and a marker file) before the system
 * handler kills the process; the next start logs `event app previous_crash …` once.
 */
object CrashRecorder {
    fun install(dir: File, book: LogBook?) {
        val marker = File(dir, "last_crash.txt")
        if (marker.exists()) {
            ForcaLog.event("app", "previous_crash", runCatching { marker.readText() }.getOrNull())
            marker.delete()
        }
        val system = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, e ->
            runCatching {
                val line = crashLine(e)
                platformCrash(line)
                book?.writeNow(line)
                marker.writeText(line)
            }
            system?.uncaughtException(thread, e)
        }
    }

    private fun platformCrash(line: String) = ForcaLog.raw(line, warn = true)
}
