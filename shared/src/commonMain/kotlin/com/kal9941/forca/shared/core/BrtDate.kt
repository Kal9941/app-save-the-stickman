package com.kal9941.forca.shared.core

import kotlin.time.Clock
import kotlin.time.ExperimentalTime

private const val BRT_OFFSET_SECONDS = -3 * 3600L // Brazil has no DST since 2019

/** Today in Brasília ("YYYY-MM-DD"); [epochSeconds] for tests. Civil date from days (H. Hinnant's algorithm). */
@OptIn(ExperimentalTime::class)
fun brtDate(epochSeconds: Long = Clock.System.now().epochSeconds): String {
    val days = Math.floorDiv(epochSeconds + BRT_OFFSET_SECONDS, 86_400L)
    val z = days + 719_468
    val era = Math.floorDiv(z, 146_097L)
    val doe = z - era * 146_097
    val yoe = (doe - doe / 1_460 + doe / 36_524 - doe / 146_096) / 365
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val d = doy - (153 * mp + 2) / 5 + 1
    val m = if (mp < 10) mp + 3 else mp - 9
    val y = yoe + era * 400 + if (m <= 2) 1 else 0
    return "${y.toString().padStart(4, '0')}-${m.toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}"
}
