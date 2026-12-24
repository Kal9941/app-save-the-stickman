package com.kal9941.forca

import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.ui.language.hourCount
import com.kal9941.forca.ui.language.isBrasiliaTime
import com.kal9941.forca.ui.language.nextReset
import com.kal9941.forca.ui.language.oneFinalDot
import com.kal9941.forca.ui.screens.ranking.BRASILIA
import java.time.Instant
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** R6-09: every turn is 00:00 in Brasília, told in the player's own time. */
class ResetTimeTest {
    private val now = Instant.parse("2026-12-24T15:00:00Z") // a Thursday
    private val losAngeles = ZoneId.of("America/Los_Angeles")

    private fun local(kind: RankingKind, zone: ZoneId, at: Instant = now) = nextReset(kind, at, zone).toLocalDateTime().toString()

    @Test
    fun resetFallsOnThePreviousDay() {
        assertEquals("2026-12-24T19:00", local(RankingKind.Daily, losAngeles))
        assertEquals("2026-12-27T19:00", local(RankingKind.Weekly, losAngeles)) // Sunday
        assertEquals("2026-12-31T19:00", local(RankingKind.Monthly, losAngeles))
    }

    @Test
    fun halfHourZone() = assertEquals("2026-12-24T23:30", local(RankingKind.Daily, ZoneId.of("America/St_Johns")))

    @Test
    fun resetLaterTheSameNight() = assertEquals("2026-12-25T04:00", local(RankingKind.Daily, ZoneId.of("Europe/Madrid")))

    @Test
    fun afterMidnightInBrasiliaTheNextOneIsTomorrow() =
        assertEquals("2026-12-26T00:00", local(RankingKind.Daily, BRASILIA, Instant.parse("2026-12-25T03:00:00Z")))

    @Test
    fun brasiliaKeepsMidnight() {
        assertTrue(isBrasiliaTime(nextReset(RankingKind.Daily, now, BRASILIA)))
        assertTrue(isBrasiliaTime(nextReset(RankingKind.Daily, now, ZoneId.of("America/Argentina/Buenos_Aires"))))
        assertFalse(isBrasiliaTime(nextReset(RankingKind.Daily, now, losAngeles)))
    }

    @Test
    fun timeThatEndsInADotEndsTheSentence() {
        assertEquals("Cambia a las 9:00 p. m.", oneFinalDot("Cambia a las 9:00 p. m.."))
        assertEquals("Troca às 19:00.", oneFinalDot("Troca às 19:00."))
    }

    @Test // Halifax is at -3 in summer and -4 in winter: only the offset at the reset counts
    fun offsetAtTheResetDecides() {
        val halifax = ZoneId.of("America/Halifax")
        assertTrue(isBrasiliaTime(nextReset(RankingKind.Daily, Instant.parse("2026-07-01T15:00:00Z"), halifax)))
        assertFalse(isBrasiliaTime(nextReset(RankingKind.Monthly, Instant.parse("2026-10-31T15:00:00Z").plusSeconds(86_400), halifax)))
        assertTrue(isBrasiliaTime(nextReset(RankingKind.Monthly, Instant.parse("2026-10-15T15:00:00Z"), halifax)))
    }

    @Test
    fun hourForThePlural() {
        assertEquals(listOf(24, 1, 19), listOf(0, 1, 19).map { hourCount(it, is24Hour = true) })
        assertEquals(listOf(12, 1, 12, 7), listOf(0, 1, 12, 19).map { hourCount(it, is24Hour = false) })
    }
}
