package com.studytrack.india.domain.model

data class GeofenceLocation(
    val id: Long = 0,
    val subjectId: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val createdAt: Long
)
