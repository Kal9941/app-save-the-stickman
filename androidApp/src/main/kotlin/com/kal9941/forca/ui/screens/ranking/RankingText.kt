package com.kal9941.forca.ui.screens.ranking

import com.kal9941.forca.shared.ranking.RankingKind
import java.time.LocalDate
import java.time.ZoneId

/** Every ranking period turns at 00:00 here (D-45). */
val BRASILIA: ZoneId = ZoneId.of("America/Sao_Paulo")

fun todayInBrasilia(): LocalDate = LocalDate.now(BRASILIA)

private val months = listOf(
    "janeiro", "fevereiro", "março", "abril", "maio", "junho",
    "julho", "agosto", "setembro", "outubro", "novembro", "dezembro",
)

/** pt-BR month name, lower case ("dezembro"). */
fun monthName(month: Int): String = months[month - 1]

private fun dayMonth(d: LocalDate) = "%02d/%02d".format(d.dayOfMonth, d.monthValue)

private fun monthLabel(d: LocalDate, today: LocalDate) =
    if (d.year == today.year) monthName(d.monthValue) else "${monthName(d.monthValue)} de ${d.year}"

/** A closed period as people say it: "17/12", "07/12 a 13/12", "novembro" (year only when not [today]'s). */
fun periodLabel(kind: RankingKind, periodStart: String, today: LocalDate): String {
    val start = LocalDate.parse(periodStart)
    return when (kind) {
        RankingKind.Daily -> dayMonth(start)
        RankingKind.Weekly -> "${dayMonth(start)} a ${dayMonth(start.plusDays(6))}"
        RankingKind.Monthly -> monthLabel(start, today)
    }
}

/** The period after the one that closed, for "Ver o ranking de dezembro" (monthly) and the like. */
fun nextPeriodLabel(kind: RankingKind, periodStart: String, today: LocalDate): String {
    val start = LocalDate.parse(periodStart)
    val next = when (kind) {
        RankingKind.Daily -> start.plusDays(1)
        RankingKind.Weekly -> start.plusWeeks(1)
        RankingKind.Monthly -> start.plusMonths(1)
    }
    return periodLabel(kind, next.toString(), today)
}

/** pt-BR thousands: 1240 → "1.240". */
/**
 * R5-07 (D-52): the monthly turn card says the level restarted when the month that just began is under the
 * monthly-level rule (`game_rules.monthly_level_from`, ISO dates compare as strings).
 */
fun levelResetOnTurn(kind: RankingKind, periodStart: String, monthlyLevelFrom: String?): Boolean {
    if (kind != RankingKind.Monthly || monthlyLevelFrom == null) return false
    return LocalDate.parse(periodStart).plusMonths(1).toString() >= monthlyLevelFrom
}

fun points(n: Int): String = "%,d".format(java.util.Locale.forLanguageTag("pt-BR"), n)
