package com.studytrack.india.domain.model

import com.studytrack.india.core.model.AttendanceCategoryStatus
import com.studytrack.india.core.model.StudentProfile

data class AttendancePdfModel(
    val studentProfile: StudentProfile,
    val studentProfileLabel: String,
    val periodName: String,
    val attendanceThreshold: Int,
    val generatedAtPretty: String,
    val subjects: List<AttendancePdfSubject>,
    val pillarHeld: Int,
    val pillarHeldTheory: Int,
    val pillarAttendedTheory: Int,
    val pillarPercentTheory: Float,
    val pillarHeldPractical: Int,
    val pillarAttendedPractical: Int,
    val pillarPercentPractical: Float,
    val pillarHeldClinical: Int,
    val pillarAttendedClinical: Int,
    val pillarPercentClinical: Float
)

data class AttendancePdfSubject(
    val code: String,
    val name: String,
    val held: Int,
    val attended: Int,
    val currentPercent: Float,
    val maxAchievablePercent: Float,
    val categoryStatus: AttendanceCategoryStatus,
    val records: List<AttendancePdfRecord>,
    val clinicalPostings: List<AttendancePdfPosting>
)

data class AttendancePdfRecord(
    val dateLabel: String,
    val slotLabel: String,
    val statusLabel: String,
    val markedSourceLabel: String,
    val notes: String?
)

data class AttendancePdfPosting(
    val department: String,
    val hoursDone: Int,
    val minHours: Int,
    val hoursShort: Int
)
