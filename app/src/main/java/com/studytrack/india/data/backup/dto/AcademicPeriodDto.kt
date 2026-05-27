package com.studytrack.india.data.backup.dto

import com.studytrack.india.core.model.MbbsPhase
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.model.AcademicPeriod
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Serializable
data class AcademicPeriodDto(
    val id: Long,
    val name: String,
    val startDate: String,     // yyyy-MM-dd
    val endDate: String,       // yyyy-MM-dd
    val profileType: String,   // StudentProfile.name
    val mbbsPhase: String?,    // MbbsPhase.name or null
    val createdAt: Long
)

fun AcademicPeriod.toDto(): AcademicPeriodDto = AcademicPeriodDto(
    id = id,
    name = name,
    startDate = startDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
    endDate = endDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
    profileType = profileType.name,
    mbbsPhase = mbbsPhase?.name,
    createdAt = createdAt
)

fun AcademicPeriodDto.toDomain(): AcademicPeriod = AcademicPeriod(
    id = id,
    name = name,
    startDate = LocalDate.parse(startDate),
    endDate = LocalDate.parse(endDate),
    profileType = StudentProfile.valueOf(profileType),
    mbbsPhase = mbbsPhase?.let { MbbsPhase.valueOf(it) },
    createdAt = createdAt
)
