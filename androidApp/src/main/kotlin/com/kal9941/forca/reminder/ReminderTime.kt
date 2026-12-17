package com.kal9941.forca.reminder

import java.time.Duration
import java.time.ZonedDateTime

/** Time from [now] to the next [hour]:00 in [now]'s zone; exactly at that hour it aims at the next day. */
fun delayUntilNext(now: ZonedDateTime, hour: Int = 9): Duration {
    var target = now.toLocalDate().atTime(hour, 0).atZone(now.zone)
    if (!target.isAfter(now)) target = target.plusDays(1)
    return Duration.between(now, target)
}

/**
 * Whether the pending reminder must be (re)enqueued for [target] (the next 9:00, epoch ms): none pending, or
 * its run drifted more than [toleranceMillis] away (Doze, clock or zone change). A running worker is left
 * alone: it enqueues its own next run when it finishes.
 */
fun needsReschedule(running: Boolean, pendingNextRun: Long?, target: Long, toleranceMillis: Long = 15 * 60_000L): Boolean = when {
    running -> false
    pendingNextRun == null -> true
    else -> kotlin.math.abs(pendingNextRun - target) > toleranceMillis
}
