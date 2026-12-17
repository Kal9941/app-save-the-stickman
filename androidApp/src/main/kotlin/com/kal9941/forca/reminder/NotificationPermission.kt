package com.kal9941.forca.reminder

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.kal9941.forca.shared.core.ForcaLog

/** Whether the app may notify, re-read on every resume (the player may change it in system settings). */
class NotificationPermission(
    val granted: Boolean,
    /** Shows the Android 13+ prompt; below 13 there is none, so the app's notification settings open. */
    val request: () -> Unit,
    /** Android's "show rationale": false both before the first ask and after a permanent denial. */
    val rationale: () -> Boolean,
    val openSystemSettings: () -> Unit,
)

@Composable
fun rememberNotificationPermission(onResult: (Boolean) -> Unit): NotificationPermission {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val read = { NotificationManagerCompat.from(context).areNotificationsEnabled() }
    var granted by remember { mutableStateOf(read()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { granted = read() }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        granted = read()
        ForcaLog.event("reminder", "permission", if (ok) "granted" else "denied")
        onResult(ok)
    }
    val openSettings = {
        context.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
    return NotificationPermission(
        granted = granted,
        request = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            else openSettings()
        },
        rationale = {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) == true
        },
        openSystemSettings = openSettings,
    )
}
