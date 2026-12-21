package com.kal9941.forca

import com.kal9941.forca.ui.components.stackDialogActions
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** [R-UISTD] DialogActions: side by side when both labels are short, stacked otherwise (R2 artboards 13, 21). */
class DialogActionsTest {
    @Test
    fun shortLabelsStaySideBySide() = assertFalse(stackDialogActions("Sair", "Ficar"))

    @Test // R6-03, artboards 52/54
    fun deleteLabelsStaySideBySide() {
        assertFalse(stackDialogActions("Apagar conta", "Manter"))
        assertFalse(stackDialogActions("Apagar dados", "Manter"))
    }

    @Test // the pill does not grow with the system font: 12 letters stop fitting, 9 ("Agora não") still do at 130%
    fun largeFontStacksSooner() {
        assertTrue(stackDialogActions("Apagar conta", "Manter", fontScale = 1.3f))
        assertFalse(stackDialogActions("Usar dica", "Agora não", fontScale = 1.3f))
    }

    @Test
    fun longLabelStacks() = assertTrue(stackDialogActions("Entrar e descartar", "Cancelar"))

    @Test
    fun confirmOnlyNeverStacks() = assertFalse(stackDialogActions("Entendi", null))
}
