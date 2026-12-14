package com.kal9941.forca

import com.kal9941.forca.diagnostics.crashLine
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CrashLineTest {
    @Test
    fun namesClassesAndAppFrameButNotMessage() {
        val e = IllegalStateException("secret word", RuntimeException("x"))
        e.stackTrace = arrayOf(
            StackTraceElement("kotlinx.coroutines.Foo", "run", "Foo.kt", 1),
            StackTraceElement("com.kal9941.forca.ui.screens.game.GameViewModel", "guess", "GameViewModel.kt", 42),
        )
        val line = crashLine(e)
        assertTrue(line.startsWith("crash IllegalStateException < RuntimeException"), line)
        assertTrue(line.contains("GameViewModel.guess(GameViewModel.kt:42)"), line)
        assertFalse(line.contains("secret"), line)
    }
}
