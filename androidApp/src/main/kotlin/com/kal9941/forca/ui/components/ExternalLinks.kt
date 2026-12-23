package com.kal9941.forca.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.kal9941.forca.shared.core.ForcaLog

/** Opens [url] outside the app, in [appPackage] when given. False when no installed app can open it. */
fun openUrl(context: Context, url: String, appPackage: String? = null): Boolean = try {
    context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).setPackage(appPackage))
    true
} catch (_: ActivityNotFoundException) {
    false
}

private const val TERMS_URL = "https://kal9941.github.io/salve-o-boneco/termos/"

/** Hands the public Terms of use (R6-08) to [open] (false = no app can show them) and reports the failure. */
internal fun openTerms(open: (String) -> Boolean, onError: () -> Unit) {
    val opened = open(TERMS_URL)
    ForcaLog.event("nickname", "terms", if (opened) "opened" else "no_browser")
    if (!opened) onError()
}
