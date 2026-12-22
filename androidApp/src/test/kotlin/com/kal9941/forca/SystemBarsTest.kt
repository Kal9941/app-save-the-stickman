package com.kal9941.forca

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SystemBarsTest {
    /** Without styles the icons follow the phone's theme: white on the light paper when only the phone is dark. */
    @Test
    fun systemBarsNeverFollowThePhoneTheme() {
        val sources = File("src/main/kotlin").walkTopDown().filter { it.extension == "kt" }.toList()
        assertTrue(sources.any { "enableEdgeToEdge(" in it.readText() }, "no edge-to-edge call found: wrong source path?")
        val bare = sources.filter { Regex("""enableEdgeToEdge\(\s*\)""").containsMatchIn(it.readText()) }.map { it.name }
        assertEquals(emptyList(), bare)
    }
}
