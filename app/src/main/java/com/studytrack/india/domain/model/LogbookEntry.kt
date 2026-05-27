package com.studytrack.india.domain.model

import com.studytrack.india.core.model.CaseType
import com.studytrack.india.core.model.LogEntryType
import java.time.LocalDate

data class LogbookEntry(
    val id: Long,
    val subjectId: Long,
    val date: LocalDate,
    val logEntryType: LogEntryType,
    val caseType: CaseType,
    val patientInitials: String,
    val diagnosis: String,
    val procedureName: String,
    val caseNotes: String,
    val facultyName: String,
    val photoAbsolutePath: String?,
    val createdAt: Long,
    val updatedAt: Long
) {
    val isCase: Boolean get() = logEntryType == LogEntryType.CASE
    val isProcedure: Boolean get() = logEntryType == LogEntryType.PROCEDURE
}
