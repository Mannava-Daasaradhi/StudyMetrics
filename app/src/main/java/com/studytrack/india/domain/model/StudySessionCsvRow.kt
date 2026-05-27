package com.studytrack.india.domain.model

data class StudySessionCsvRow(
    val startTime: String,
    val endTime: String,
    val durationMinutes: String,
    val subjectCode: String,
    val subjectName: String,
    val notes: String
) {
    fun toArray(): Array<String> = arrayOf(
        startTime, endTime, durationMinutes,
        subjectCode, subjectName, notes
    )
    companion object {
        val HEADERS: Array<String> = arrayOf(
            "start_time", "end_time", "duration_minutes",
            "subject_code", "subject_name", "notes"
        )
    }
}
