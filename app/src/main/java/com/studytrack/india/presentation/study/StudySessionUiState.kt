package com.studytrack.india.presentation.study

import com.studytrack.india.core.model.StudySessionState
import com.studytrack.india.domain.model.Subject

data class StudySessionUiState(
    val isLoading: Boolean = true,
    val state: StudySessionState = StudySessionState.Idle,
    val activeSubject: Subject? = null,
    val availableSubjects: List<Subject> = emptyList(),
    val selectedSubjectId: Long? = null,
    val notesDraft: String = "",
    val elapsedMs: Long = 0L,
    val cancellable: Boolean = false,
    val errorMessage: String? = null,
    val isBusy: Boolean = false
)

sealed interface StudySessionEvent {
    data object NavigateBack : StudySessionEvent
    data class ShowMessage(val text: String) : StudySessionEvent
}
