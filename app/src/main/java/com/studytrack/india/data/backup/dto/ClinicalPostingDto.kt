package com.studytrack.india.data.backup.dto

import com.studytrack.india.domain.model.ClinicalPosting
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Serializable
data class ClinicalPostingDto(
    val id: Long,
    val subjectId: Long,
    val department: String,
    val postingStartDate: String,  // yyyy-MM-dd
    val postingEndDate: String,    // yyyy-MM-dd
    val minHours: Int,
    val createdAt: Long
)

fun ClinicalPosting.toDto(): ClinicalPostingDto = ClinicalPostingDto(
    id = id,
    subjectId = subjectId,
    department = department,
    postingStartDate = postingStartDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
    postingEndDate = postingEndDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
    minHours = minHours,
    createdAt = createdAt
)

fun ClinicalPostingDto.toDomain(): ClinicalPosting = ClinicalPosting(
    id = id,
    subjectId = subjectId,
    department = department,
    postingStartDate = LocalDate.parse(postingStartDate),
    postingEndDate = LocalDate.parse(postingEndDate),
    minHours = minHours,
    createdAt = createdAt
)
