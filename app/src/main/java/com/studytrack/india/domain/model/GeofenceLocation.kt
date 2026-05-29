package com.studytrack.india.domain.model

data class GeofenceLocation(
    val id: Long = 0,
    /** Owning subject, or `null` for a campus-wide geofence (resolves the current class from the timetable). */
    val subjectId: Long?,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val createdAt: Long
)
