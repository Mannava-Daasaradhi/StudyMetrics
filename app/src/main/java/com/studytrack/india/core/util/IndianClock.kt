package com.studytrack.india.core.util

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The ONLY source of date/time in the app.
 * Every module obtains LocalDate/LocalTime/ZonedDateTime through this class.
 * Direct use of LocalDate.now(), LocalTime.now(), ZoneId.systemDefault() anywhere else is a bug.
 *
 * Why: StudyTrack India is targeted at Indian students. All academic schedules,
 * attendance windows, holidays, and notifications are anchored to IST regardless of
 * the device's locale or timezone setting.
 */
@Singleton
class IndianClock @Inject constructor() {

    companion object {
        val ZONE: ZoneId = ZoneId.of("Asia/Kolkata")
    }

    fun now(): ZonedDateTime = ZonedDateTime.now(ZONE)
    fun today(): LocalDate = LocalDate.now(ZONE)
    fun currentTime(): LocalTime = LocalTime.now(ZONE)
    fun currentDateTime(): LocalDateTime = LocalDateTime.now(ZONE)

    fun toEpochMillis(date: LocalDate): Long =
        date.atStartOfDay(ZONE).toInstant().toEpochMilli()

    fun toEpochMillis(dateTime: LocalDateTime): Long =
        dateTime.atZone(ZONE).toInstant().toEpochMilli()

    fun toLocalDate(epochMillis: Long): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(ZONE).toLocalDate()

    fun toLocalDateTime(epochMillis: Long): LocalDateTime =
        Instant.ofEpochMilli(epochMillis).atZone(ZONE).toLocalDateTime()

    fun systemClock(): Clock = Clock.system(ZONE)
}
