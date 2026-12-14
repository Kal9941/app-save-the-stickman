package com.kal9941.forca.diagnostics

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * `dev` history of every [com.kal9941.forca.shared.core.ForcaLog] line in the app's private files
 * (`files/forca.log`, previous part `forca.log.1`), so a problem can be read after Logcat rotated:
 * `adb shell run-as com.kal9941.forca.dev cat files/forca.log`. Never leaves the device.
 */
class LogBook(dir: File, private val maxBytes: Long = 256 * 1024, private val clock: () -> Long = System::currentTimeMillis) {
    private val file = File(dir, "forca.log")
    private val previous = File(dir, "forca.log.1")
    private val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
    private val writer = Executors.newSingleThreadExecutor { r -> Thread(r, "forca-logbook").apply { isDaemon = true } }

    /** Off the caller's thread (lines come from the UI and from coroutines). */
    fun append(line: String) {
        val stamped = stamp(line)
        writer.execute { runCatching { write(stamped) } }
    }

    /** Synchronous, for the crash handler (the process is about to die). */
    fun writeNow(line: String) = write(stamp(line))

    @Synchronized
    private fun write(stamped: String) {
        if (file.length() > maxBytes) {
            previous.delete()
            file.renameTo(previous)
        }
        file.appendText(stamped + "\n")
    }

    private fun stamp(line: String) = synchronized(format) { format.format(Date(clock())) } + " " + line
}
