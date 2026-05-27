package com.studytrack.india.domain.model

/**
 * Logbook CSV row. NO photo path/bytes — `hasPhoto` is yes/no only.
 * Photos belong to Module 17's password-protected backup ZIP.
 */
data class LogbookCsvRow(
    val date: String,
    val subjectCode: String,
    val subjectName: String,
    val logEntryType: String,
    val caseType: String,
    val patientInitials: String,
    val diagnosisOrProcedure: String,
    val caseNotes: String,
    val facultyName: String,
    val hasPhoto: String
) {
    fun toArray(): Array<String> = arrayOf(
        date, subjectCode, subjectName,
        logEntryType, caseType, patientInitials,
        diagnosisOrProcedure, caseNotes, facultyName,
        hasPhoto
    )
    companion object {
        val HEADERS: Array<String> = arrayOf(
            "date", "subject_code", "subject_name",
            "log_entry_type", "case_type", "patient_initials",
            "diagnosis_or_procedure", "case_notes", "faculty_name",
            "has_photo"
        )
    }
}
