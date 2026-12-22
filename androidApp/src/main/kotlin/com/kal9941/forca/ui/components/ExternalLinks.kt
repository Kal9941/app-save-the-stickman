package com.kal9941.forca.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/** Opens [url] outside the app, in [appPackage] when given. False when no installed app can open it. */
fun openUrl(context: Context, url: String, appPackage: String? = null): Boolean = try {
    context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).setPackage(appPackage))
    true
} catch (_: ActivityNotFoundException) {
    false
}
