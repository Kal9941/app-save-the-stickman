package com.kal9941.forca.ui.screens.ranking

import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.ui.language.AppLanguage
import java.time.LocalDate
import java.time.Month
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

/** Every ranking period turns at 00:00 here (D-45). */
val BRASILIA: ZoneId = ZoneId.of("America/Sao_Paulo")

fun todayInBrasilia(): LocalDate = LocalDate.now(BRASILIA)

/** Month name in [lang]: "dezembro", "December". */
fun monthName(month: Int, lang: AppLanguage): String = Month.of(month).getDisplayName(TextStyle.FULL_STANDALONE, lang.locale)

/** "17/12" (pt, es) or "Dec 17" (en). */
fun dayMonth(d: LocalDate, lang: AppLanguage): String =
    DateTimeFormatter.ofPattern(if (lang == AppLanguage.En) "MMM d" else "dd/MM", lang.locale).format(d)

private fun monthLabel(d: LocalDate, today: LocalDate, lang: AppLanguage): String {
    val name = monthName(d.monthValue, lang)
    return when {
        d.year == today.year -> name
        lang == AppLanguage.En -> "$name ${d.year}"
        else -> "$name de ${d.year}"
    }
}

private fun weekLabel(start: LocalDate, lang: AppLanguage): String {
    val separator = when (lang) {
        AppLanguage.Pt -> "a"
        AppLanguage.En -> "–"
        AppLanguage.Es -> "al"
    }
    return "${dayMonth(start, lang)} $separator ${dayMonth(start.plusDays(6), lang)}"
}

/** A closed period as people say it: "17/12", "07/12 a 13/12", "novembro" (year only when not [today]'s). */
fun periodLabel(kind: RankingKind, periodStart: String, today: LocalDate, lang: AppLanguage): String {
    val start = LocalDate.parse(periodStart)
    return when (kind) {
        RankingKind.Daily -> dayMonth(start, lang)
        RankingKind.Weekly -> weekLabel(start, lang)
        RankingKind.Monthly -> monthLabel(start, today, lang)
    }
}

/** The period after the one that closed, for "Ver o ranking de dezembro" (monthly) and the like. */
fun nextPeriodLabel(kind: RankingKind, periodStart: String, today: LocalDate, lang: AppLanguage): String {
    val start = LocalDate.parse(periodStart)
    val next = when (kind) {
        RankingKind.Daily -> start.plusDays(1)
        RankingKind.Weekly -> start.plusWeeks(1)
        RankingKind.Monthly -> start.plusMonths(1)
    }
    return periodLabel(kind, next.toString(), today, lang)
}

/**
 * R5-07 (D-52): the monthly turn card says the level restarted when the month that just began is under the
 * monthly-level rule (`game_rules.monthly_level_from`, ISO dates compare as strings).
 */
fun levelResetOnTurn(kind: RankingKind, periodStart: String, monthlyLevelFrom: String?): Boolean {
    if (kind != RankingKind.Monthly || monthlyLevelFrom == null) return false
    return LocalDate.parse(periodStart).plusMonths(1).toString() >= monthlyLevelFrom
}
