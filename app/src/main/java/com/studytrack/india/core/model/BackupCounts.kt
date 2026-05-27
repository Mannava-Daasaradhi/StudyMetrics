package com.studytrack.india.core.model

import kotlinx.serialization.Serializable

@Serializable
data class BackupCounts(
    val academicPeriods: Int,
    val subjects: Int,
    val holidays: Int,
    val classSlots: Int,
    val clinicalPostings: Int,
    val attendanceRecords: Int,
    val geofenceLocations: Int,
    val subjectQrCodes: Int,
    val logbookEntries: Int,
    val studySessions: Int,
    val photos: Int
)
