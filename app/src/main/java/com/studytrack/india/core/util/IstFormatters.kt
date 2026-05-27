package com.studytrack.india.core.util

import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Centralized formatters. All formatters are zoneless — apply them only to values that
 * were already obtained from IndianClock so the underlying LocalDate/LocalTime is in IST.
 */
object IstFormatters {
    val DATE_DDMMYYYY_SLASH: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ENGLISH)
    val DATE_ISO: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    /** yyyy-MM-dd — canonical CSV date column for IST local dates. */
    val ISO_DATE: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    /** "23 May 2026" — PDF title page + record list dates. */
    val PRETTY_DATE: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
    /** "23 May 2026 14:30 IST" — PDF generated-at timestamp. */
    val PRETTY_DATE_TIME: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMM yyyy HH:mm 'IST'", Locale.ENGLISH)
    /**
     * ISO-8601 with +05:30 offset — CSV start_time/end_time for study sessions.
     * Includes offset so exported files are unambiguous in any timezone.
     */
    val ZONED_DATE_TIME: DateTimeFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME
    val TIME_HHMM_24H: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
    val TIME_HHMM_12H: DateTimeFormatter =
        DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
    val DATETIME_DISPLAY: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.ENGLISH)
    val DAY_OF_WEEK_SHORT: DateTimeFormatter =
        DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)

    val timeFormatter: DateTimeFormatter = TIME_HHMM_24H

    fun formatDate(date: java.time.LocalDate): String = date.format(DATE_DDMMYYYY_SLASH)
}
