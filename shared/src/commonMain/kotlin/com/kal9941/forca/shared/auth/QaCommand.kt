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
