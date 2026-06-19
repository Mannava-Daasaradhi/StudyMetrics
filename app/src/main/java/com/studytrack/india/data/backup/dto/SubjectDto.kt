package com.studytrack.india.data.backup.dto

import com.studytrack.india.core.model.MedicalClassType
import com.studytrack.india.core.model.SubjectType
import com.studytrack.india.domain.model.Subject

import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Serializable
data class SubjectDto(
    val id: Long,
    val academicPeriodId: Long,
    val name: String,
    val code: String,
    val subjectType: String?,
    val classType: String?,
    val credits: Int,
    val subjectColor: Int,
    val teacherName: String?,
    val department: String?,
    val minPostingHours: Int?,
    val internalAssessmentDate1: String?,  // yyyy-MM-dd
    val internalAssessmentDate2: String?,
    val createdAt: Long,
    // Default 0 keeps backups written before this feature decodable.
    val priorHeld: Int = 0,
    val priorAttended: Int = 0
)

fun Subject.toDto(): SubjectDto = SubjectDto(
    id = id,
    academicPeriodId = academicPeriodId,
    name = name,
    code = code,
    subjectType = subjectType?.name,
    classType = classType?.name,
    credits = credits,
    subjectColor = subjectColor,
    teacherName = teacherName,
    department = department,
    minPostingHours = minPostingHours,
    internalAssessmentDate1 = internalAssessmentDate1
        ?.format(DateTimeFormatter.ISO_LOCAL_DATE),
    internalAssessmentDate2 = internalAssessmentDate2
        ?.format(DateTimeFormatter.ISO_LOCAL_DATE),
    createdAt = createdAt,
    priorHeld = priorHeld,
    priorAttended = priorAttended
)

fun SubjectDto.toDomain(): Subject = Subject(
    id = id,
    academicPeriodId = academicPeriodId,
    name = name,
    code = code,
    subjectType = subjectType?.let { SubjectType.valueOf(it) },
    classType = classType?.let { MedicalClassType.valueOf(it) },
    credits = credits,
    subjectColor = subjectColor,
    teacherName = teacherName,
    department = department,
    minPostingHours = minPostingHours,
    internalAssessmentDate1 = internalAssessmentDate1?.let { LocalDate.parse(it) },
    internalAssessmentDate2 = internalAssessmentDate2?.let { LocalDate.parse(it) },
    createdAt = createdAt,
    priorHeld = priorHeld,
    priorAttended = priorAttended
)
