package com.studytrack.india.core.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Material3 DatePicker uses UTC milliseconds to represent a calendar date,
 * regardless of device timezone. These helpers convert between LocalDate and the
 * picker's UTC representation.
 *
 * IMPORTANT: do NOT route DatePicker values through IndianClock — the picker's
 * input/output is UTC-based by API contract. Once you have the LocalDate, every
 * downstream operation uses IndianClock.ZONE (Asia/Kolkata).
 */
object DatePickerUtil {
    fun toUtcMillis(date: LocalDate): Long =
        date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    fun fromUtcMillis(utcMillis: Long): LocalDate =
        Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()
}
