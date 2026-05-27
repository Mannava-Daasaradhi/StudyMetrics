package com.studytrack.india.presentation.study

import com.studytrack.india.domain.model.StudySession
import com.studytrack.india.domain.model.Subject
import java.time.LocalDate

data class StudyHistoryUiState(
    val isLoading: Boolean = true,
    val sessions: List<StudySession> = emptyList(),
    val subjects: Map<Long, Subject> = emptyMap(),
    val fromDate: LocalDate? = null,
    val toDate: LocalDate? = null,
    val subjectFilterId: Long? = null,
    val showDateRangePicker: Boolean = false,
    val dailyTotalsMinutes: Map<LocalDate, Int> = emptyMap(),
    val errorMessage: String? = null
)

sealed interface StudyHistoryEvent {
    data class NavigateToDetail(val sessionId: Long) : StudyHistoryEvent
    data object NavigateBack : StudyHistoryEvent
}
