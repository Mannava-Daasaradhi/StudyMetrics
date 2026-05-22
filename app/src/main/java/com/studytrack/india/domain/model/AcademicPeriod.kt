package com.studytrack.india.domain.model

import com.studytrack.india.core.model.MbbsPhase
import com.studytrack.india.core.model.StudentProfile
import java.time.LocalDate

data class AcademicPeriod(
    val id: Long,
    val name: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val profileType: StudentProfile,
    val mbbsPhase: MbbsPhase?,
    val createdAt: Long
) {
    val isMedical: Boolean get() = profileType == StudentProfile.MEDICAL
    val durationDays: Long get() = endDate.toEpochDay() - startDate.toEpochDay() + 1

    fun containsDate(date: LocalDate): Boolean =
        !date.isBefore(startDate) && !date.isAfter(endDate)

    companion object {
        const val MAX_NAME_LENGTH: Int = 50
    }
}
