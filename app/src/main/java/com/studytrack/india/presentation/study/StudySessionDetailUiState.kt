package com.studytrack.india.presentation.study

import com.studytrack.india.domain.model.StudySession
import com.studytrack.india.domain.model.Subject

data class StudySessionDetailUiState(
    val isLoading: Boolean = true,
    val session: StudySession? = null,
    val subject: Subject? = null,
    val notesDraft: String = "",
    val isEditingNotes: Boolean = false,
    val showDeleteConfirm: Boolean = false,
    val errorMessage: String? = null
)

sealed interface StudySessionDetailEvent {
    data object NavigateBack : StudySessionDetailEvent
    data class ShowMessage(val text: String) : StudySessionDetailEvent
}
