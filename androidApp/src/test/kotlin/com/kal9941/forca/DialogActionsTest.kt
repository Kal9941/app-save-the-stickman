package com.kal9941.forca

import com.kal9941.forca.ui.components.stackDialogActions
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** [R-UISTD] DialogActions: side by side when both labels are short, stacked otherwise (R2 artboards 13, 21). */
class DialogActionsTest {
    @Test
    fun shortLabelsStaySideBySide() = assertFalse(stackDialogActions("Sair", "Ficar"))

    @Test
    fun longLabelStacks() = assertTrue(stackDialogActions("Entrar e descartar", "Cancelar"))

    @Test
    fun confirmOnlyNeverStacks() = assertFalse(stackDialogActions("Entendi", null))
}
