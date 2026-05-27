package com.studytrack.india.domain.model

import com.studytrack.india.core.model.CaseType
import com.studytrack.india.core.model.LogEntryType
import java.time.LocalDate

data class LogbookFilter(
    val subjectId: Long? = null,
    val fromDate: LocalDate? = null,
    val toDate: LocalDate? = null,
    val caseType: CaseType? = null,
    val logEntryType: LogEntryType? = null
) {
    val isUnfiltered: Boolean
        get() = fromDate == null && toDate == null &&
                caseType == null && logEntryType == null
}
