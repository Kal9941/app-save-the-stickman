package com.kal9941.forca.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kal9941.forca.R

/** Guest taps "Ver ranking" (R2 artboard 12): sign in with Google or stay a guest. */
@Composable
fun LoginDialog(onGoogle: () -> Unit, onDismiss: () -> Unit, onEmail: (() -> Unit)? = null) {
    val google = stringResource(R.string.home_google)
    StandardDialog(
        tagPrefix = "login",
        title = stringResource(R.string.login_title),
        body = stringResource(R.string.login_body),
        confirmText = google,
        cancelText = stringResource(R.string.login_cancel),
        onConfirm = onGoogle,
        onDismiss = onDismiss,
        confirmSlot = { m -> GoogleButton(google, onGoogle, "login_button_confirm", m) },
        // R5-03 artboard 35: email + password as the second way in; hidden while null (D-56)
        extraSlot = onEmail?.let { email -> { m -> SecondaryButton(stringResource(R.string.login_email), email, "login_button_email", m) } },
    )
}
