package com.kal9941.forca.shared.core

import kotlin.concurrent.Volatile

/**
 * The app's only log, tag `Forca`, one line per entry. Never body, token, key or word.
 * - calls: `rpc guess_letter -> 200 (115 ms)` ([timed]);
 * - events: `event <area> <name> [detail]` — screen, session, account, notice, settings, app.
 * [sink] also receives every line (the `dev` history file, Crashlytics breadcrumbs); [callFailed] receives
 * every failed call except no network (Crashlytics non-fatals).
 */
object ForcaLog {
    @Volatile var sink: ((String) -> Unit)? = null
    @Volatile var callFailed: ((op: String, name: String, status: String) -> Unit)? = null

    fun call(op: String, name: String, status: String, ms: Long) {
        raw("$op $name -> $status ($ms ms)")
        if (status != OK && status != AppError.Offline.message) {
            callFailed?.let { runCatching { it(op, name, status) } } // reporting must never break the app
        }
    }

    fun event(area: String, name: String, detail: String? = null) = raw(eventLine(area, name, detail))

    /** A pre-formatted line (e.g. the Google sheet diagnostics); [warn] raises the Logcat level. */
    fun raw(line: String, warn: Boolean = false) {
        platformLog(line, warn)
        sink?.let { runCatching { it(line) } } // the history file must never break the app
    }
}

/** `event <area> <name> [detail]`, the detail on one line and at most 200 characters. */
fun eventLine(area: String, name: String, detail: String?): String {
    val d = detail?.replace(Regex("\\s+"), " ")?.trim()?.take(200)
    return if (d.isNullOrEmpty()) "event $area $name" else "event $area $name $d"
}

private const val OK = "200"

/** Writes one line to the platform log (Logcat on Android). */
expect fun platformLog(line: String, warn: Boolean)
