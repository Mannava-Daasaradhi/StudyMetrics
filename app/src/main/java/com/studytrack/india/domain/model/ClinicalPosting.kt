package com.studytrack.india.domain.model

import java.time.LocalDate

data class ClinicalPosting(
    val id: Long,
    val subjectId: Long,
    val department: String,
    val postingStartDate: LocalDate,
    val postingEndDate: LocalDate,
    val minHours: Int,
    val createdAt: Long
) {
    val durationDays: Long
        get() = postingEndDate.toEpochDay() - postingStartDate.toEpochDay() + 1

    fun containsDate(date: LocalDate): Boolean =
        !date.isBefore(postingStartDate) && !date.isAfter(postingEndDate)

    companion object {
        const val MAX_DEPARTMENT_LENGTH: Int = 50
        const val MIN_HOURS: Int = 1
        const val MAX_HOURS: Int = 500
    }
}
