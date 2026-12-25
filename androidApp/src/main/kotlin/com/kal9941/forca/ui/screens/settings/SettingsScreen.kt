package com.kal9941.forca.ui.screens.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kal9941.forca.R
import com.kal9941.forca.ui.language.AppLanguage
import com.kal9941.forca.shared.auth.AccountInfo
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.ui.components.DangerButton
import com.kal9941.forca.ui.components.GoogleButton
import com.kal9941.forca.ui.components.SecondaryButton
import com.kal9941.forca.ui.components.LoadingSection
import com.kal9941.forca.ui.components.ScreenHeader
import com.kal9941.forca.ui.components.StandardDialog
import com.kal9941.forca.ui.components.TextButtonStd
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing

/**
 * Settings (R2 artboards 23 signed in / 24 guest), opened by the Home gear. The only place that
 * shows the Google account and "Sair da conta".
 */
@Composable
fun SettingsScreen(
    darkMode: Boolean,
    onDarkMode: (Boolean) -> Unit,
    notifyChecked: Boolean,
    onNotify: (Boolean) -> Unit,
    account: SettingsAccount,
    googleBusy: Boolean,
    signingOut: Boolean,
    version: String,
    onBack: () -> Unit,
    onGoogle: () -> Unit,
    onSwitchAccount: () -> Unit,
    onSignOut: () -> Unit,
    onNickname: () -> Unit = {},
    onEmail: (() -> Unit)? = null,
    deleting: Boolean = false,
    onDelete: () -> Unit = {},
    onPrivacy: () -> Unit = {},
    /** Null = no "Idioma" row (languages off, R6-09). */
    language: AppLanguage? = null,
    onLanguage: () -> Unit = {},
    /** Null = no "Como jogar" row (a server without the guided game's bonus, R6-10). */
    onHowTo: (() -> Unit)? = null,
) {
    val leaving = signingOut || deleting
    var askDelete by rememberSaveable { mutableStateOf(false) }
    var askLogout by rememberSaveable { mutableStateOf(false) }
    // stay until the sign-out, deletion or Google switch finishes: leaving would cancel it half-way
    BackHandler(enabled = leaving || googleBusy) {}
    if (askLogout) {
        StandardDialog(
            tagPrefix = "logout",
            title = stringResource(R.string.logout_title),
            body = stringResource(R.string.logout_body),
            confirmText = stringResource(R.string.logout_confirm),
            cancelText = stringResource(R.string.logout_cancel),
            confirmDanger = true,
            onConfirm = { askLogout = false; onSignOut() },
            onDismiss = { askLogout = false },
        )
    }
    if (askDelete) DeleteDialog(account.isGuest, onConfirm = { askDelete = false; onDelete() }, onDismiss = { askDelete = false })
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = Spacing.lg).padding(bottom = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            ScreenHeader(
                stringResource(R.string.settings_title),
                { if (!leaving) onBack() },
                "settings_button_back",
                titleTag = "settings_text_title",
            )
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                Section(stringResource(R.string.settings_section_look), "settings_text_section_look") {
                    SwitchRow(
                        stringResource(R.string.settings_dark),
                        stringResource(R.string.settings_dark_hint),
                        darkMode,
                        onDarkMode,
                        tag = "dark",
                    )
                    if (language != null) {
                        ValueRow(
                            stringResource(R.string.settings_language), stringResource(languageName(language)),
                            "settings_button_language", "settings_text_language",
                        ) { if (!leaving && !googleBusy) onLanguage() }
                    }
                }
                // the 9:00 reminder is for accounts only (D-41): guests never see the section
                if (!account.loading && !account.isGuest) {
                    Section(stringResource(R.string.settings_section_notify), "settings_text_section_notify") {
                        SwitchRow(
                            stringResource(R.string.settings_notify),
                            stringResource(if (notifyChecked) R.string.settings_notify_hint_on else R.string.settings_notify_hint_off),
                            notifyChecked,
                            onNotify,
                            tag = "notify",
                        )
                    }
                }
                if (onHowTo != null) {
                    ValueRow(
                        stringResource(R.string.settings_howto), stringResource(R.string.settings_howto_hint),
                        "settings_button_howto", "settings_text_howto",
                    ) { if (!leaving && !googleBusy) onHowTo() }
                }
                Section(stringResource(R.string.settings_section_account), "settings_text_section_account") {
                    when {
                        account.loading -> LoadingSection("settings_loading_account")
                        account.isGuest -> {
                            Text(
                                stringResource(R.string.settings_guest),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = Spacing.xs).testTag("settings_text_guest"),
                            )
                            GoogleButton(stringResource(R.string.home_google), { if (!deleting) onGoogle() }, "settings_button_google", loading = googleBusy)
                            // hidden while null (D-56: no Auth SMTP)
                            if (onEmail != null) SecondaryButton(stringResource(R.string.login_email), { if (!googleBusy && !deleting) onEmail() }, "settings_button_email")
                            DeleteButton(R.string.settings_delete_guest, deleting) { if (!googleBusy) askDelete = true }
                        }
                        else -> {
                            AccountButton(account.info, googleBusy) { if (!leaving) onSwitchAccount() }
                            if (account.nicknameKnown) NicknameRow(account.nickname) { if (!googleBusy && !leaving) onNickname() }
                            DangerButton(
                                stringResource(R.string.settings_logout),
                                { if (!googleBusy && !deleting) askLogout = true },
                                "settings_button_logout",
                                loading = signingOut,
                            )
                            DeleteButton(R.string.settings_delete, deleting) { if (!googleBusy && !signingOut) askDelete = true }
                        }
                    }
                }
            }
            // fixed footer, guest and account alike (R6-03, artboards 61-63): Play wants the policy inside the app
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                TextButtonStd(
                    stringResource(R.string.settings_privacy),
                    onPrivacy,
                    "settings_button_privacy",
                    externalLabel = stringResource(R.string.settings_privacy_external),
                )
                Text(
                    stringResource(R.string.settings_version, version),
                    style = MaterialTheme.typography.bodySmall,
                    color = ForcaThemeExt.colors.muted,
                    modifier = Modifier.testTag("settings_text_version"),
                )
            }
        }
    }
}

/** "Apagar conta" / "Apagar meus dados" (R6-03, artboards 51/53): a quiet red link, last in the section. */
@Composable
private fun DeleteButton(@StringRes label: Int, loading: Boolean, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        TextButtonStd(stringResource(label), onClick, "settings_button_delete", loading = loading, danger = true)
    }
}

/** D-50 warning (artboards 52/54); the guest has no account, so the wording speaks of data. */
@Composable
private fun DeleteDialog(isGuest: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    StandardDialog(
        tagPrefix = "delete",
        title = stringResource(if (isGuest) R.string.delete_guest_title else R.string.delete_title),
        body = stringResource(if (isGuest) R.string.delete_guest_body else R.string.delete_body),
        confirmText = stringResource(if (isGuest) R.string.delete_guest_confirm else R.string.delete_confirm),
        cancelText = stringResource(R.string.delete_cancel),
        confirmDanger = true,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    ) {
        Text(
            stringResource(R.string.delete_warning),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.testTag("delete_text_warning"),
        )
    }
}

@Composable
private fun Section(title: String, tag: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(
            title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = Spacing.xs).testTag(tag),
        )
        content()
    }
}

/** "Modo escuro" row: the whole row toggles (48 dp+ target); the switch carries the automation id. */
@Composable
private fun SwitchRow(title: String, hint: String, on: Boolean, onChange: (Boolean) -> Unit, tag: String) {
    val shape = RoundedCornerShape(Buttons.cardRadius)
    Surface(
        checked = on,
        onCheckedChange = onChange,
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(Buttons.border, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).testTag("settings_row_$tag"),
    ) {
        Row(
            Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.testTag("settings_text_$tag"),
                )
                Text(
                    hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    // the row's second line (state wording for the reminder; Q-004)
                    modifier = Modifier.testTag("settings_text_${tag}_hint"),
                )
            }
            Switch(checked = on, onCheckedChange = null, modifier = Modifier.testTag("settings_switch_$tag"))
        }
    }
}

/** "Apelido" row: the public nickname (or "Escolha seu apelido"); tapping opens the nickname dialog. */
@Composable
private fun NicknameRow(nickname: String?, onClick: () -> Unit) {
    ValueRow(
        stringResource(R.string.settings_nickname),
        nickname ?: stringResource(R.string.settings_nickname_none),
        "settings_button_nickname", "settings_text_nickname",
        highlight = nickname == null,
        onClick = onClick,
    )
}

/** A label, its current value and a chevron; [highlight] = nothing chosen yet. */
@Composable
private fun ValueRow(label: String, value: String, tag: String, valueTag: String, highlight: Boolean = false, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(Buttons.cardRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(Buttons.border, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .semantics(mergeDescendants = true) { contentDescription = "$label, $value" }
            .testTag(tag),
    ) {
        Row(
            Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelMedium)
                Text(
                    value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag(valueTag),
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

/** The signed-in Google account as a button (R2 artboard 23); tapping picks another Google account. */
@Composable
private fun AccountButton(info: AccountInfo?, busy: Boolean, onClick: () -> Unit) {
    val title = info?.name ?: info?.email ?: stringResource(R.string.settings_account_fallback)
    val email = info?.email?.takeIf { info.name != null }
    // an email account (R5-03, artboard 40) has no Google account to switch: no badge, no chevron, not clickable
    val isEmail = info?.isEmail == true
    val state = stringResource(if (isEmail) R.string.settings_account_email else R.string.settings_account_state)
    val shape = RoundedCornerShape(Buttons.cardRadius)
    val modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 72.dp)
        .semantics(mergeDescendants = true) { contentDescription = listOfNotNull(title, email, state).joinToString(", ") }
        .testTag("settings_button_account")
    val content: @Composable () -> Unit = {
        Row(
            Modifier.padding(horizontal = Spacing.md, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(44.dp).background(MaterialTheme.colorScheme.primary, CircleShape).testTag("settings_image_account"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(info?.initial ?: "?", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary)
                }
                if (!isEmail) Image(
                    painterResource(R.drawable.ic_google_g),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(start = 30.dp, top = 30.dp)
                        .size(18.dp)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .padding(2.dp),
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("settings_text_account_name"),
                )
                if (email != null) {
                    Text(
                        email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("settings_text_account_email"),
                    )
                }
                Text(
                    state,
                    style = MaterialTheme.typography.bodySmall,
                    color = ForcaThemeExt.colors.success,
                    modifier = Modifier.testTag("settings_text_account_state"),
                )
            }
            if (busy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(Spacing.lg).testTag("settings_button_account_loading"),
                    strokeWidth = Spacing.xs / 2,
                )
            } else if (!isEmail) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
        }
    }
    // an email account is information, not a button: a plain Surface (TalkBack must not read "disabled")
    if (isEmail) {
        Surface(shape = shape, color = MaterialTheme.colorScheme.surface, border = BorderStroke(Buttons.border, MaterialTheme.colorScheme.outline), modifier = modifier, content = content)
    } else {
        Surface(
            onClick = onClick,
            enabled = !busy,
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(Buttons.border, MaterialTheme.colorScheme.outline),
            modifier = modifier,
            content = content,
        )
    }
}

private const val PRIVACY_POLICY_URL = "https://kal9941.github.io/salve-o-boneco/privacidade/"

/** Hands the public privacy policy to [open] (false = no app can show it) and reports the failure. */
internal fun openPrivacyPolicy(open: (String) -> Boolean, onError: () -> Unit) {
    val opened = open(PRIVACY_POLICY_URL)
    ForcaLog.event("settings", "privacy", if (opened) "opened" else "no_browser")
    if (!opened) onError()
}

/** The "Avisar da palavra do dia" switch shows on only when the setting is on and Android lets the app notify. */
fun notifyRowChecked(enabled: Boolean, permitted: Boolean): Boolean = enabled && permitted

/** What a tap on the reminder row does. */
enum class NotifyTap { Toggle, RequestPermission, OpenSystemSettings }

/**
 * Turning the reminder on without the permission asks for it; after a permanent denial (asked before and
 * Android shows no rationale) the system prompt no longer appears, so the app's notification settings open.
 */
fun notifyTap(turningOn: Boolean, permitted: Boolean, asked: Boolean, rationale: Boolean): NotifyTap = when {
    !turningOn || permitted -> NotifyTap.Toggle
    asked && !rationale -> NotifyTap.OpenSystemSettings
    else -> NotifyTap.RequestPermission
}
