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
