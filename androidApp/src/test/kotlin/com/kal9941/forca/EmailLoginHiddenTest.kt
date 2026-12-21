package com.kal9941.forca

import kotlin.test.Test
import kotlin.test.assertFalse

/**
 * D-56 (db `B-014`, 2026-12-20): the Gmail account used as Auth SMTP was cancelled, so email + password
 * login is hidden — linking is Google only. The email code stays for when an own-domain sender exists.
 */
class EmailLoginHiddenTest {
    @Test
    fun emailLoginIsHidden() {
        assertFalse(BuildConfig.EMAIL_LOGIN_ENABLED)
    }
}
