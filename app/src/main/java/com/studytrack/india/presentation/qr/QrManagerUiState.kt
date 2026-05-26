package com.studytrack.india.presentation.qr

import com.studytrack.india.domain.model.Subject

data class SubjectQrRow(
    val subject: Subject,
    val hasCode: Boolean,
    val rotatedAtMillis: Long?
)

data class QrManagerUiState(
    val isLoading: Boolean = true,
    val rows: List<SubjectQrRow> = emptyList(),
    val emptyStateMessage: String? = null
)

sealed interface QrManagerEvent {
    data class ShowMessage(val text: String) : QrManagerEvent
}
