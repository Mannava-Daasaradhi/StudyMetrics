package com.studytrack.india.data.backup.dto

import com.studytrack.india.domain.model.SubjectQrCode
import kotlinx.serialization.Serializable

@Serializable
data class SubjectQrCodeDto(
    val id: Long,
    val subjectId: Long,
    val code: String,
    val rotatedAt: Long,
    val createdAt: Long
)

fun SubjectQrCode.toDto(): SubjectQrCodeDto = SubjectQrCodeDto(
    id = id,
    subjectId = subjectId,
    code = code,
    rotatedAt = rotatedAt,
    createdAt = createdAt
)

fun SubjectQrCodeDto.toDomain(): SubjectQrCode = SubjectQrCode(
    id = id,
    subjectId = subjectId,
    code = code,
    rotatedAt = rotatedAt,
    createdAt = createdAt
)
