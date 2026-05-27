package com.studytrack.india.core.model

enum class ExportType(
    val displayName: String,
    val description: String,
    val fileExtension: String,
    val mimeType: String,
    val requiresDateRange: Boolean,
    val medicalOnly: Boolean,
    val warnBeforeGenerate: Boolean
) {
    ATTENDANCE_PDF(
        displayName = "Attendance summary (PDF)",
        description = "Printable / shareable attendance report for the active period.",
        fileExtension = "pdf",
        mimeType = "application/pdf",
        requiresDateRange = false,
        medicalOnly = false,
        warnBeforeGenerate = false
    ),
    ATTENDANCE_CSV(
        displayName = "Attendance records (CSV)",
        description = "Every marked attendance row, with subject + slot context.",
        fileExtension = "csv",
        mimeType = "text/csv",
        requiresDateRange = true,
        medicalOnly = false,
        warnBeforeGenerate = false
    ),
    STUDY_SESSION_CSV(
        displayName = "Study sessions (CSV)",
        description = "Your study timer log, with duration and subject tagging.",
        fileExtension = "csv",
        mimeType = "text/csv",
        requiresDateRange = true,
        medicalOnly = false,
        warnBeforeGenerate = false
    ),
    LOGBOOK_CSV(
        displayName = "Logbook entries (CSV)",
        description = "Case + procedure log. Text only — photos are not included.",
        fileExtension = "csv",
        mimeType = "text/csv",
        requiresDateRange = true,
        medicalOnly = true,
        warnBeforeGenerate = true
    ),
    SUBJECT_CSV(
        displayName = "Subjects (CSV)",
        description = "Backup of your subject list for the active period.",
        fileExtension = "csv",
        mimeType = "text/csv",
        requiresDateRange = false,
        medicalOnly = false,
        warnBeforeGenerate = false
    );

    val isPdf: Boolean get() = this == ATTENDANCE_PDF
}
