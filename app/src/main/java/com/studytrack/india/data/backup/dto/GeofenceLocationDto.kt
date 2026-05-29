package com.studytrack.india.data.backup.dto

import com.studytrack.india.domain.model.GeofenceLocation
import kotlinx.serialization.Serializable

@Serializable
data class GeofenceLocationDto(
    val id: Long,
    val subjectId: Long? = null,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val createdAt: Long
)

fun GeofenceLocation.toDto(): GeofenceLocationDto = GeofenceLocationDto(
    id = id,
    subjectId = subjectId,
    name = name,
    latitude = latitude,
    longitude = longitude,
    createdAt = createdAt
)

fun GeofenceLocationDto.toDomain(): GeofenceLocation = GeofenceLocation(
    id = id,
    subjectId = subjectId,
    name = name,
    latitude = latitude,
    longitude = longitude,
    createdAt = createdAt
)
