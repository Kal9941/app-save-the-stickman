package com.kal9941.forca.diagnostics

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.kal9941.forca.shared.core.ForcaLog

/** A failed Supabase call reported to Crashlytics as a non-fatal; carries no server data (no word, email or token). */
class CallFailure(message: String) : Exception(message)

/**
 * `auth requestEmailLink -> contract unexpected_failure`, with one synthetic frame
 * `supabase.auth.requestEmailLink(contract_unexpected_failure)`: Crashlytics groups issues by the top
 * frames, so each call and status becomes its own issue instead of one issue for every failure.
 */
fun callFailure(op: String, name: String, status: String): CallFailure =
    CallFailure("$op $name -> $status").apply {
        stackTrace = arrayOf(StackTraceElement("supabase.$op", name, status.replace(Regex("\\W+"), "_"), -1))
    }

/**
 * Sends the [ForcaLog] lines to Crashlytics: every line as a breadcrumb (attached to the next crash or
 * non-fatal), every failed call except no network as a non-fatal. Active only when Firebase is configured
 * (`androidApp/google-services.json`, docs/FIREBASE_CRASHLYTICS_SETUP.md); otherwise does nothing.
 */
object CrashlyticsReporter {
    /** Returns the breadcrumb sink, or null when Firebase is not configured in this build. */
    fun install(context: Context, flavor: String): ((String) -> Unit)? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        val crashlytics = FirebaseCrashlytics.getInstance()
        crashlytics.setCustomKey("flavor", flavor)
        ForcaLog.callFailed = { op, name, status -> crashlytics.recordException(callFailure(op, name, status)) }
        return crashlytics::log
    }
}
