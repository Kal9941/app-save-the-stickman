package com.kal9941.forca.shared.auth

/** A test-only session command carried by intent extras in the `dev` flavor (D-36, spec §6.7). */
sealed interface QaCommand {
    /** Sign in with the allow-listed QA email/password account. */
    data class Login(val email: String, val password: String) : QaCommand {
        override fun toString() = "Login(***)" // never log the credentials
    }

    /** Drop any session and start as a brand-new anonymous guest. */
    data object Guest : QaCommand
}

const val QA_EXTRA_EMAIL = "qa_email"
const val QA_EXTRA_PASSWORD = "qa_password"
const val QA_EXTRA_GUEST = "qa_guest"

/** The command in [extras], or null when QA login is disabled (`prod`) or the extras are absent or incomplete. */
fun parseQaCommand(extras: Map<String, String?>, enabled: Boolean): QaCommand? {
    if (!enabled) return null
    if (extras[QA_EXTRA_GUEST] == "true") return QaCommand.Guest
    val email = extras[QA_EXTRA_EMAIL]?.takeIf { it.isNotBlank() } ?: return null
    val password = extras[QA_EXTRA_PASSWORD]?.takeIf { it.isNotBlank() } ?: return null
    return QaCommand.Login(email, password)
}

const val QA_EXTRA_NOTIFY = "qa_notify"

/** `qa_notify=true` (dev only, R5-02): run the 9:00 reminder check now, so the suite need not wait for 9:00. */
fun parseQaNotify(extras: Map<String, String?>, enabled: Boolean): Boolean = enabled && extras[QA_EXTRA_NOTIFY] == "true"

const val QA_EXTRA_MIN_VERSION = "qa_min_version"

/** `qa_min_version=<code>` (dev only, R6-06): the minimum `versionCode` to pretend the server asks for; null = the real one. */
fun parseQaMinVersion(extras: Map<String, String?>, enabled: Boolean): Int? =
    if (enabled) extras[QA_EXTRA_MIN_VERSION]?.toIntOrNull() else null

const val QA_EXTRA_GUIDE = "qa_guide"

/**
 * `qa_guide` (dev only, R6-10): the value to store as "guide seen", or null to leave it. "true" = the guide opens again
 * for a new guest, "false" = never opens; any other QA session skips it, so the suite's scenarios start in a normal game.
 */
fun qaGuideSeen(extras: Map<String, String?>, enabled: Boolean): Boolean? = when {
    !enabled -> null
    extras[QA_EXTRA_GUIDE] == "true" -> false
    extras[QA_EXTRA_GUIDE] == "false" -> true
    parseQaCommand(extras, enabled) != null -> true
    else -> null
}
