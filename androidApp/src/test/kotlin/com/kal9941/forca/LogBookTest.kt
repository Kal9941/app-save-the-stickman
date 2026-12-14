package com.kal9941.forca

import com.kal9941.forca.diagnostics.LogBook
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LogBookTest {
    private val dir: File = Files.createTempDirectory("logbook").toFile()

    @Test
    fun appendsTimestampedLines() {
        val book = LogBook(dir, maxBytes = 10_000, clock = { 0L })
        book.writeNow("event screen Home")
        val line = File(dir, "forca.log").readLines().single()
        assertTrue(line.endsWith(" event screen Home"), line)
        assertTrue(Regex("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3} ").containsMatchIn(line), line)
    }

    @Test
    fun rotatesWhenFull() {
        val book = LogBook(dir, maxBytes = 100, clock = { 0L })
        repeat(10) { book.writeNow("line $it " + "x".repeat(20)) }
        assertTrue(File(dir, "forca.log.1").exists())
        assertTrue(File(dir, "forca.log").length() <= 100 + 60)
        assertEquals("line 9", File(dir, "forca.log").readLines().last().split(" ").drop(2).take(2).joinToString(" "))
    }
}
