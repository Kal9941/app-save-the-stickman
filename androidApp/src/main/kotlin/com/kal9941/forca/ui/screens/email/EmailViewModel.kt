package com.kal9941.forca.ui.screens.email

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kal9941.forca.AppContainer
import com.kal9941.forca.shared.auth.EmailError
import com.kal9941.forca.shared.auth.EmailOutcome
import com.kal9941.forca.shared.auth.RESEND_SECONDS
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class EmailTab { Create, SignIn }

/** Where the email screen is (R5-03 artboards 36–39). */
sealed interface EmailStep {
    data class Form(val tab: EmailTab) : EmailStep

    /** Waiting for the code that confirms a new account. */
    data class Code(val email: String) : EmailStep

    /** "Esqueci a senha": code + new password. */
    data class Reset(val email: String) : EmailStep
}

data class EmailUi(
    val step: EmailStep = EmailStep.Form(EmailTab.Create),
    val email: String = "",
    val password: String = "",
    val code: String = "",
    val newPassword: String = "",
    /** Shown under its field; notices (offline, rate limit, generic) are events instead. */
    val fieldError: EmailError? = null,
    val busy: Boolean = false,
    /** Seconds until "Reenviar código" is enabled. */
    val resendIn: Int = 0,
    /** D-34: the guest's points while the discard dialog is open. */
    val confirmPoints: Int? = null,
)

/** The error a field shows; the rest are notices. */
val EmailError.isFieldError: Boolean
    get() = this in setOf(EmailError.InvalidEmail, EmailError.EmailTaken, EmailError.WeakPassword, EmailError.WrongCredentials, EmailError.WrongCode)

/** The state after an [EmailOutcome] (pure; `AccountCreated`/`SignedIn` leave the screen through an event). */
fun reduce(ui: EmailUi, outcome: EmailOutcome): EmailUi {
    val idle = ui.copy(busy = false)
    return when (outcome) {
        is EmailOutcome.CodeSent -> {
            val step = when (val s = ui.step) {
                is EmailStep.Form -> if (s.tab == EmailTab.Create) EmailStep.Code(outcome.email) else EmailStep.Reset(outcome.email)
                else -> s // resend: same step, the typed code stays
            }
            idle.copy(step = step, fieldError = null, resendIn = RESEND_SECONDS)
        }
        is EmailOutcome.NeedsConfirm -> idle.copy(confirmPoints = outcome.guestPoints)
        is EmailOutcome.Failed -> if (outcome.error.isFieldError) idle.copy(fieldError = outcome.error) else idle
        EmailOutcome.AccountCreated, EmailOutcome.SignedIn, is EmailOutcome.PasswordNotSet -> idle
    }
}

sealed interface EmailEvent {
    /**
     * Leave to a fresh Home: "Conta criada." ([created]) or "Conta conectada."; [passwordSaved] false →
     * the notice says to set the password with "Esqueci a senha" instead.
     */
    data class Done(val created: Boolean, val passwordSaved: Boolean = true) : EmailEvent

    data class Notice(val error: EmailError) : EmailEvent
}

class EmailViewModel(private val container: AppContainer, initialTab: EmailTab) : ViewModel() {
    private val _ui = MutableStateFlow(EmailUi(step = EmailStep.Form(initialTab)))
    val ui = _ui.asStateFlow()

    private val _events = Channel<EmailEvent>(Channel.BUFFERED)
    val events: ReceiveChannel<EmailEvent> = _events

    private var timer: Job? = null

    /** The same call with `confirmed = true`, run when the player accepts the D-34 dialog. */
    private var afterConfirm: (suspend (EmailUi) -> EmailOutcome)? = null
    private val account get() = container.email

    fun onTab(tab: EmailTab) = _ui.update { it.copy(step = EmailStep.Form(tab), fieldError = null) }
    fun onEmail(v: String) = _ui.update { it.copy(email = v, fieldError = null) }
    fun onPassword(v: String) = _ui.update { it.copy(password = v, fieldError = null) }
    fun onCode(v: String) = _ui.update { it.copy(code = v, fieldError = null) }
    fun onNewPassword(v: String) = _ui.update { it.copy(newPassword = v, fieldError = null) }

    fun create() = run { s -> account.create(s.email, s.password) }
    fun signIn() {
        afterConfirm = { s -> account.signIn(s.email, s.password, confirmed = true) }
        run { s -> account.signIn(s.email, s.password, confirmed = false) }
    }

    fun forgot() {
        afterConfirm = { s -> account.startReset(s.email, confirmed = true) }
        run { s -> account.startReset(s.email, confirmed = false) }
    }

    fun confirmCode() = run { s -> account.confirmCode((s.step as EmailStep.Code).email, s.code, s.password) }
    fun saveNewPassword() = run { s -> account.finishReset((s.step as EmailStep.Reset).email, s.code, s.newPassword) }

    fun resend() = run { s ->
        when (val step = s.step) {
            is EmailStep.Code -> account.resendCode(step.email)
            is EmailStep.Reset -> account.startReset(step.email, confirmed = true)
            is EmailStep.Form -> EmailOutcome.Failed(EmailError.Generic)
        }
    }

    /** D-34 dialog: the player accepted discarding the guest's progress. */
    fun confirmDiscard() {
        val action = afterConfirm ?: return
        _ui.update { it.copy(confirmPoints = null) }
        run(action)
    }

    fun dismissDiscard() = _ui.update { it.copy(confirmPoints = null) }

    /** Back from the code/reset step returns to the form; false = leave the screen. */
    fun back(): Boolean {
        val s = _ui.value
        if (s.busy) return true
        return when (s.step) {
            is EmailStep.Code -> { _ui.update { it.copy(step = EmailStep.Form(EmailTab.Create), code = "", fieldError = null) }; true }
            is EmailStep.Reset -> { _ui.update { it.copy(step = EmailStep.Form(EmailTab.SignIn), code = "", newPassword = "", fieldError = null) }; true }
            is EmailStep.Form -> false
        }
    }

    private fun run(call: suspend (EmailUi) -> EmailOutcome) {
        val state = _ui.value
        if (state.busy) return
        _ui.update { it.copy(busy = true, fieldError = null) }
        viewModelScope.launch {
            val outcome = call(state)
            _ui.update { reduce(it, outcome) }
            when (outcome) {
                is EmailOutcome.CodeSent -> startTimer()
                is EmailOutcome.Failed -> if (!outcome.error.isFieldError) _events.send(EmailEvent.Notice(outcome.error))
                EmailOutcome.AccountCreated, EmailOutcome.SignedIn, is EmailOutcome.PasswordNotSet -> {
                    container.lastResult = null
                    container.syncReminder()
                    _events.send(
                        when (outcome) {
                            is EmailOutcome.PasswordNotSet -> EmailEvent.Done(created = outcome.created, passwordSaved = false)
                            else -> EmailEvent.Done(created = outcome == EmailOutcome.AccountCreated)
                        },
                    )
                }
                is EmailOutcome.NeedsConfirm -> Unit
            }
        }
    }

    private fun startTimer() {
        timer?.cancel()
        timer = viewModelScope.launch {
            while (_ui.value.resendIn > 0) {
                delay(1_000)
                _ui.update { it.copy(resendIn = (it.resendIn - 1).coerceAtLeast(0)) }
            }
        }
    }
}
