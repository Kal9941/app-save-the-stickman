package com.kal9941.forca.ui.screens.email

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import com.kal9941.forca.R
import com.kal9941.forca.shared.auth.EmailError
import com.kal9941.forca.ui.components.CodeInput
import com.kal9941.forca.ui.components.PrimaryButton
import com.kal9941.forca.ui.components.ScreenHeader
import com.kal9941.forca.ui.components.StandardCard
import com.kal9941.forca.ui.components.TextButtonStd
import com.kal9941.forca.ui.components.TextInput
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing

/** Callbacks of [EmailScreen], one per action (keeps the screen free of the ViewModel). */
class EmailActions(
    val onBack: () -> Unit,
    val onTab: (EmailTab) -> Unit,
    val onEmail: (String) -> Unit,
    val onPassword: (String) -> Unit,
    val onCode: (String) -> Unit,
    val onNewPassword: (String) -> Unit,
    val onCreate: () -> Unit,
    val onSignIn: () -> Unit,
    val onForgot: () -> Unit,
    val onConfirm: () -> Unit,
    val onSaveNewPassword: () -> Unit,
    val onResend: () -> Unit,
    val onChangeEmail: () -> Unit,
)

/** The field text of a field error (R5-03). */
@Composable
fun emailFieldText(e: EmailError?): String? = when (e) {
    EmailError.InvalidEmail -> stringResource(R.string.email_error_invalid)
    EmailError.EmailTaken -> stringResource(R.string.email_error_taken)
    EmailError.WeakPassword -> stringResource(R.string.email_error_weak)
    EmailError.WrongCredentials -> stringResource(R.string.email_error_credentials)
    EmailError.WrongCode -> stringResource(R.string.email_error_code)
    else -> null
}

/** "Entrar com email" (R5-03 artboards 36–39): Criar conta · Entrar, the code step and "Esqueci a senha". */
@Composable
fun EmailScreen(ui: EmailUi, actions: EmailActions) {
    BackHandler(onBack = actions.onBack)
    val title = when (ui.step) {
        is EmailStep.Form -> stringResource(R.string.email_title)
        is EmailStep.Code -> stringResource(R.string.email_code_screen_title)
        is EmailStep.Reset -> stringResource(R.string.email_reset_title)
    }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = Spacing.lg).padding(bottom = Spacing.lg)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            ScreenHeader(title, actions.onBack, "email_button_back", titleTag = "email_text_title")
            when (val step = ui.step) {
                is EmailStep.Form -> FormStep(ui, step.tab, actions)
                is EmailStep.Code -> CodeStep(ui, step.email, actions)
                is EmailStep.Reset -> ResetStep(ui, step.email, actions)
            }
        }
    }
}

@Composable
private fun Tabs(tab: EmailTab, enabled: Boolean, onTab: (EmailTab) -> Unit) {
    Row(
        Modifier.fillMaxWidth().selectableGroup()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Buttons.radius * 2))
            .padding(Spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        for ((t, label, tag) in listOf(
            Triple(EmailTab.Create, R.string.email_tab_create, "email_tab_create"),
            Triple(EmailTab.SignIn, R.string.email_tab_signin, "email_tab_signin"),
        )) {
            val on = t == tab
            Surface(
                color = if (on) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surface,
                contentColor = if (on) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(Buttons.radius * 2),
                modifier = Modifier.weight(1f).heightIn(min = Buttons.compact).testTag(tag)
                    .selectable(selected = on, enabled = enabled, role = Role.Tab, onClick = { onTab(t) }),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(stringResource(label), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun FormStep(ui: EmailUi, tab: EmailTab, a: EmailActions) {
    Tabs(tab, enabled = !ui.busy, onTab = a.onTab)
    val error = emailFieldText(ui.fieldError)
    val emailError = error.takeIf { ui.fieldError == EmailError.InvalidEmail || ui.fieldError == EmailError.EmailTaken }
    val passwordError = error.takeIf { ui.fieldError == EmailError.WeakPassword || ui.fieldError == EmailError.WrongCredentials }
    StandardCard(tag = "email_card_form") {
        TextInput(
            ui.email, a.onEmail, stringResource(R.string.email_field_address), "email_field_address",
            error = emailError, enabled = !ui.busy, keyboardType = KeyboardType.Email, messagePrefix = "email_address",
        )
        TextInput(
            ui.password, a.onPassword, stringResource(R.string.email_field_password), "email_field_password",
            support = if (tab == EmailTab.Create) stringResource(R.string.email_password_support) else null,
            error = passwordError, enabled = !ui.busy, secret = true, messagePrefix = "email_password",
            onDone = if (tab == EmailTab.Create) a.onCreate else a.onSignIn,
        )
        if (tab == EmailTab.Create) {
            Muted(stringResource(R.string.email_create_info), "email_text_create_info")
            PrimaryButton(stringResource(R.string.email_button_create), a.onCreate, "email_button_create", loading = ui.busy)
        } else {
            TextButtonStd(stringResource(R.string.email_forgot), a.onForgot, "email_button_forgot")
            PrimaryButton(stringResource(R.string.email_button_signin), a.onSignIn, "email_button_signin", loading = ui.busy)
        }
    }
    if (tab == EmailTab.SignIn) Muted(stringResource(R.string.email_signin_info), "email_text_signin_info")
}

@Composable
private fun CodeStep(ui: EmailUi, email: String, a: EmailActions) {
    StandardCard(tag = "email_card_code") {
        Text(stringResource(R.string.email_code_title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("email_text_code_title"))
        Muted(stringResource(R.string.email_code_info, email), "email_text_code_info")
        CodeInput(ui.code, a.onCode, "email_field_code", error = emailFieldText(ui.fieldError), enabled = !ui.busy, onDone = a.onConfirm)
        PrimaryButton(stringResource(R.string.email_button_confirm), a.onConfirm, "email_button_confirm", loading = ui.busy)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Resend(ui, a.onResend)
            TextButtonStd(stringResource(R.string.email_change), a.onChangeEmail, "email_button_change")
        }
    }
    Muted(stringResource(R.string.email_spam), "email_text_spam")
}

@Composable
private fun ResetStep(ui: EmailUi, email: String, a: EmailActions) {
    val error = emailFieldText(ui.fieldError)
    StandardCard(tag = "email_card_reset") {
        Muted(stringResource(R.string.email_reset_info, email), "email_text_reset_info")
        CodeInput(ui.code, a.onCode, "email_field_code", error = error.takeIf { ui.fieldError == EmailError.WrongCode }, enabled = !ui.busy)
        TextInput(
            ui.newPassword, a.onNewPassword, stringResource(R.string.email_field_new_password), "email_field_new_password",
            support = stringResource(R.string.email_password_support), error = error.takeIf { ui.fieldError == EmailError.WeakPassword },
            enabled = !ui.busy, secret = true, messagePrefix = "email_new_password", onDone = a.onSaveNewPassword,
        )
        PrimaryButton(stringResource(R.string.email_button_save), a.onSaveNewPassword, "email_button_save", loading = ui.busy)
        Resend(ui, a.onResend)
    }
}

@Composable
private fun Resend(ui: EmailUi, onResend: () -> Unit) {
    if (ui.resendIn > 0) {
        Muted(stringResource(R.string.email_resend_wait, ui.resendIn / 60, ui.resendIn % 60), "email_text_resend_wait")
    } else {
        TextButtonStd(stringResource(R.string.email_resend), onResend, "email_button_resend", loading = ui.busy)
    }
}

@Composable
private fun Muted(text: String, tag: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = ForcaThemeExt.colors.muted, modifier = Modifier.testTag(tag))
}
