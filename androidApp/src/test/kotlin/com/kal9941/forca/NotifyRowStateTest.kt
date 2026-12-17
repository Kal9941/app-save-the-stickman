package com.kal9941.forca

import com.kal9941.forca.ui.screens.settings.NotifyTap
import com.kal9941.forca.ui.screens.settings.notifyRowChecked
import com.kal9941.forca.ui.screens.settings.notifyTap
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotifyRowStateTest {
    @Test
    fun checkedOnlyWhenEnabledAndPermitted() {
        assertTrue(notifyRowChecked(enabled = true, permitted = true))
        assertFalse(notifyRowChecked(enabled = true, permitted = false))
        assertFalse(notifyRowChecked(enabled = false, permitted = true))
    }

    @Test
    fun turningOffIsAPlainToggle() =
        assertEquals(NotifyTap.Toggle, notifyTap(turningOn = false, permitted = false, asked = true, rationale = false))

    @Test
    fun turningOnWithPermissionIsAPlainToggle() =
        assertEquals(NotifyTap.Toggle, notifyTap(turningOn = true, permitted = true, asked = false, rationale = false))

    @Test
    fun turningOnNeverAskedRequestsPermission() =
        assertEquals(NotifyTap.RequestPermission, notifyTap(turningOn = true, permitted = false, asked = false, rationale = false))

    @Test
    fun turningOnAfterPermanentDenialOpensSystemSettings() =
        assertEquals(NotifyTap.OpenSystemSettings, notifyTap(turningOn = true, permitted = false, asked = true, rationale = false))

    @Test
    fun turningOnAfterOneDenialRequestsAgain() =
        assertEquals(NotifyTap.RequestPermission, notifyTap(turningOn = true, permitted = false, asked = true, rationale = true))
}
