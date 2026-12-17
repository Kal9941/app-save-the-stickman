package com.kal9941.forca

import com.kal9941.forca.reminder.delayUntilNext
import com.kal9941.forca.reminder.needsReschedule
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReminderTimeTest {
    private val sp = ZoneId.of("America/Sao_Paulo")
    private fun at(month: Int, day: Int, h: Int, m: Int, s: Int = 0) = ZonedDateTime.of(2026, month, day, h, m, s, 0, sp)

    @Test
    fun justBeforeNineAimsAtToday() = assertEquals(Duration.ofSeconds(30), delayUntilNext(at(12, 17, 8, 59, 30)))

    @Test
    fun exactlyNineAimsAtTomorrow() = assertEquals(Duration.ofHours(24), delayUntilNext(at(12, 17, 9, 0)))

    @Test
    fun eveningAimsAtTomorrowMorning() = assertEquals(Duration.ofMinutes(11 * 60 + 45), delayUntilNext(at(12, 17, 21, 15)))

    @Test
    fun newYearsEveRollsOverTheYear() = assertEquals(Duration.ofMinutes(9 * 60 + 1), delayUntilNext(at(12, 31, 23, 59)))
}

class ReminderRescheduleTest {
    private val nine = 1_800_000_000_000L
    private val min = 60_000L

    @Test
    fun noPendingWorkIsScheduled() = assertTrue(needsReschedule(running = false, pendingNextRun = null, target = nine))

    // the worker schedules its own next run when it finishes: never replace it mid-run
    @Test
    fun runningWorkIsLeftAlone() = assertFalse(needsReschedule(running = true, pendingNextRun = null, target = nine))

    @Test
    fun pendingRunNearNineIsKept() = assertFalse(needsReschedule(running = false, pendingNextRun = nine + 5 * min, target = nine))

    // Doze delays or a clock/zone change moved the run away from 9:00
    @Test
    fun driftedRunIsRecalibrated() {
        assertTrue(needsReschedule(running = false, pendingNextRun = nine + 40 * min, target = nine))
        assertTrue(needsReschedule(running = false, pendingNextRun = nine - 60 * min, target = nine))
    }
}
