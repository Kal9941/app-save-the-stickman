package com.kal9941.forca

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.profile.NicknameProblem
import com.kal9941.forca.shared.profile.NicknameResult
import com.kal9941.forca.ui.screens.nickname.nicknameErrorRes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Field errors under "Apelido" (artboard 19); everything else is a notice or closes the dialog. */
class NicknameMessagesTest {
    @Test
    fun fieldErrorsByResult() {
        assertEquals(R.string.nickname_error_taken, nicknameErrorRes(NicknameResult.Taken))
        assertEquals(R.string.nickname_error_invalid, nicknameErrorRes(NicknameResult.Invalid(NicknameProblem.Length)))
        assertEquals(R.string.nickname_error_invalid, nicknameErrorRes(NicknameResult.Invalid(NicknameProblem.Charset)))
        assertEquals(R.string.nickname_error_not_allowed, nicknameErrorRes(NicknameResult.NotAllowed))
        assertNull(nicknameErrorRes(NicknameResult.Saved("x")))
        assertNull(nicknameErrorRes(NicknameResult.LoginRequired))
        assertNull(nicknameErrorRes(NicknameResult.Failed(AppError.Offline)))
    }
}
