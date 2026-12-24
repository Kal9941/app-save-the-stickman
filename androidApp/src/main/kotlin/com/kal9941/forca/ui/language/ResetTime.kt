package com.kal9941.forca.ui.language

import android.content.res.Configuration
import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.core.app.LocaleManagerCompat
import com.kal9941.forca.R
import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.ui.screens.ranking.BRASILIA
import com.kal9941.forca.ui.screens.ranking.dayMonth
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

/** The next turn of [kind] after [now] (00:00 in Brasília, D-45) on a clock in [zone]. */
fun nextReset(kind: RankingKind, now: Instant, zone: ZoneId): ZonedDateTime {
    val today = now.atZone(BRASILIA).toLocalDate()
    val day = when (kind) {
        RankingKind.Daily -> today.plusDays(1)
        RankingKind.Weekly -> today.with(TemporalAdjusters.next(DayOfWeek.MONDAY))
        RankingKind.Monthly -> today.with(TemporalAdjusters.firstDayOfNextMonth())
    }
    return day.atStartOfDay(BRASILIA).withZoneSameInstant(zone)
}

/** The player's clock reads the same as Brasília's at [reset]: the texts can say "midnight". */
fun isBrasiliaTime(reset: ZonedDateTime): Boolean = reset.offset == ZoneOffset.ofHours(-3)

/** "… 9:00 p. m.." → "… 9:00 p. m.": a time that ends in a dot also ends the sentence. */
fun oneFinalDot(text: String): String = if (text.endsWith("..")) text.dropLast(1) else text

@Composable
fun currentReset(kind: RankingKind): ZonedDateTime = nextReset(kind, Instant.now(), ZoneId.systemDefault())

/** "à meia-noite", or "às 19:00" away from Brasília's time (12 or 24 h as the phone is set). */
@Composable
fun resetPhrase(reset: ZonedDateTime): String =
    if (isBrasiliaTime(reset)) stringResource(R.string.reset_at_midnight)
    else pluralStringResource(R.plurals.reset_at_time, hourCount(reset.hour, is24Hour()), clockTime(reset))

/** "até a meia-noite", or "até as 19:00". */
@Composable
fun resetUntilPhrase(reset: ZonedDateTime): String =
    if (isBrasiliaTime(reset)) stringResource(R.string.reset_until_midnight)
    else pluralStringResource(R.plurals.reset_until_time, hourCount(reset.hour, is24Hour()), clockTime(reset))

/** Text [id] whose last argument is the daily [resetPhrase]. */
@Composable
fun dailyResetText(@StringRes id: Int, vararg args: Any): String =
    oneFinalDot(stringResource(id, *args, resetPhrase(currentReset(RankingKind.Daily))))

/** Text [atMidnight] on Brasília's time; elsewhere [local], whose argument is the daily [resetPhrase]. */
@Composable
fun resetHourText(@StringRes atMidnight: Int, @StringRes local: Int): String {
    val reset = currentReset(RankingKind.Daily)
    return if (isBrasiliaTime(reset)) stringResource(atMidnight) else stringResource(local, resetPhrase(reset))
}

/** Text [atMidnight] on Brasília's time; elsewhere [local], whose last arguments are the local day and [resetPhrase]. */
@Composable
fun resetDayText(kind: RankingKind, @StringRes atMidnight: Int, @StringRes local: Int, vararg args: Any): String {
    val reset = currentReset(kind)
    return if (isBrasiliaTime(reset)) stringResource(atMidnight, *args)
    else stringResource(local, *args, dayMonth(reset.toLocalDate(), currentLanguage()), resetPhrase(reset))
}

/** Plural count for the hour on screen; 0 counts as 24, or "00:30" would read "à" instead of "às". */
fun hourCount(hour: Int, is24Hour: Boolean): Int = if (is24Hour) hour.takeIf { it != 0 } ?: 24 else (hour + 11) % 12 + 1

/** As the phone's own clock: with the format on automatic it follows the phone's language, not the app's. */
@Composable
private fun is24Hour(): Boolean {
    val context = LocalContext.current
    val phone = LocaleManagerCompat.getSystemLocales(context)[0] ?: return DateFormat.is24HourFormat(context)
    return DateFormat.is24HourFormat(context.createConfigurationContext(Configuration().also { it.setLocale(phone) }))
}

@Composable
private fun clockTime(reset: ZonedDateTime): String {
    val locale = currentLanguage().locale
    val skeleton = if (is24Hour()) "Hm" else "hm"
    return DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale).format(reset)
}
