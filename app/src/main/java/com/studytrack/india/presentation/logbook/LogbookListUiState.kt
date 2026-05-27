package com.studytrack.india.presentation.logbook

import com.studytrack.india.core.model.CaseType
import com.studytrack.india.core.model.LogEntryType
import com.studytrack.india.domain.model.LogbookEntry
import com.studytrack.india.domain.model.LogbookFilter
import com.studytrack.india.domain.model.Subject
import java.time.LocalDate

data class LogbookListUiState(
    val isLoading: Boolean = true,
    val scopedSubject: Subject? = null,
    val allSubjects: List<Subject> = emptyList(),
    val entries: List<LogbookEntry> = emptyList(),
    val filter: LogbookFilter = LogbookFilter(),
    val showSubjectPicker: Boolean = false,
    val showDateRangePicker: Boolean = false,
    val errorMessage: String? = null
)

sealed interface LogbookListEvent {
    data class NavigateToEdit(val subjectId: Long, val entryId: Long?) : LogbookListEvent
    data class NavigateToDetail(val entryId: Long) : LogbookListEvent
    data class ShowMessage(val text: String) : LogbookListEvent
}
