package app.orbit.feature.home

import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

internal fun formatTime(now: ZonedDateTime, is24Hour: Boolean, locale: Locale): String {
    val pattern = if (is24Hour) "HH:mm" else "h:mm"
    return now.format(DateTimeFormatter.ofPattern(pattern, locale))
}

/** O [pattern] vem do sistema (DateFormat.getBestDateTimePattern), respeitando o idioma do aparelho. */
internal fun formatDate(now: ZonedDateTime, pattern: String, locale: Locale): String =
    now.format(DateTimeFormatter.ofPattern(pattern, locale))
