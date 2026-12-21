package com.kal9941.forca

import com.kal9941.forca.shared.auth.EmailError
import com.kal9941.forca.shared.auth.EmailOutcome
import com.kal9941.forca.ui.screens.email.EmailStep
import com.kal9941.forca.ui.screens.email.EmailTab
import com.kal9941.forca.ui.screens.email.EmailUi
import com.kal9941.forca.ui.screens.email.reduce
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class EmailStateTest {
    private val create = EmailUi(step = EmailStep.Form(EmailTab.Create), email = "a@b.co", password = "Senha#123", busy = true)
    private val signIn = create.copy(step = EmailStep.Form(EmailTab.SignIn))

    @Test
    fun codeSentMovesToTheCodeStepWithTheResendTimer() {
        val ui = reduce(create, EmailOutcome.CodeSent("a@b.co"))
        assertEquals(EmailStep.Code("a@b.co"), ui.step)
        assertEquals(60, ui.resendIn)
        assertEquals(false, ui.busy)
    }

    @Test
    fun resetCodeMovesToTheResetStep() {
        assertEquals(EmailStep.Reset("a@b.co"), reduce(signIn, EmailOutcome.CodeSent("a@b.co")).step)
    }

    @Test
    fun resendKeepsTheStepAndRestartsTheTimer() {
        val code = create.copy(step = EmailStep.Code("a@b.co"), code = "48", resendIn = 0)
        val ui = reduce(code, EmailOutcome.CodeSent("a@b.co"))
        assertEquals(EmailStep.Code("a@b.co"), ui.step)
        assertEquals(60, ui.resendIn)
        assertEquals("48", ui.code)
    }

    @Test
    fun takenEmailShowsUnderTheEmail() {
        val ui = reduce(create, EmailOutcome.Failed(EmailError.EmailTaken))
        assertEquals(EmailError.EmailTaken, ui.fieldError)
        assertEquals(create.step, ui.step)
        assertEquals("a@b.co", ui.email)
    }

    @Test
    fun wrongCodeKeepsTheCodeStep() {
        val code = create.copy(step = EmailStep.Code("a@b.co"), code = "481236")
        val ui = reduce(code, EmailOutcome.Failed(EmailError.WrongCode))
        assertEquals(EmailStep.Code("a@b.co"), ui.step)
        assertEquals(EmailError.WrongCode, ui.fieldError)
    }

    @Test
    fun offlineAndRateLimitAreNoticesNotFieldErrors() {
        for (e in listOf(EmailError.Offline, EmailError.RateLimited, EmailError.SendFailed, EmailError.Generic, EmailError.EmailNotConfirmed)) {
            val ui = reduce(create, EmailOutcome.Failed(e))
            assertNull(ui.fieldError, "$e")
            assertEquals(create.copy(busy = false), ui)
        }
    }

    @Test
    fun passwordNotSetLeavesTheFormIdle() {
        assertEquals(create.copy(busy = false), reduce(create, EmailOutcome.PasswordNotSet(created = true)))
    }

    @Test
    fun needsConfirmOpensTheDialog() {
        assertEquals(140, reduce(signIn, EmailOutcome.NeedsConfirm(140)).confirmPoints)
    }
}
