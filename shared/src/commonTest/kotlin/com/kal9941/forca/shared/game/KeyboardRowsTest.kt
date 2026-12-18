package com.kal9941.forca.shared.game

import kotlin.test.Test
import kotlin.test.assertEquals

/** Keyboard layout (operator, 2026-12-18): the short last row is centred, V under P and Z under T. */
class KeyboardRowsTest {
    private val rows = keyboardRows()

    @Test
    fun sevenSlotsPerRow() {
        assertEquals(4, rows.size)
        rows.forEach { assertEquals(KEYBOARD_COLUMNS, it.size) }
    }

    @Test
    fun lastRowIsCentred() {
        assertEquals(listOf(null, 'V', 'W', 'X', 'Y', 'Z', null), rows.last())
        assertEquals(rows[2].indexOf('P'), rows[3].indexOf('V'))
        assertEquals(rows[2].indexOf('T'), rows[3].indexOf('Z'))
    }

    @Test
    fun everyLetterOnce() {
        assertEquals(('A'..'Z').toList(), rows.flatten().filterNotNull())
    }
}
