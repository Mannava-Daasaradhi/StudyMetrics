package com.studytrack.india.presentation.logbook

import androidx.compose.ui.graphics.ImageBitmap
import com.studytrack.india.domain.model.LogbookEntry
import com.studytrack.india.domain.model.Subject

data class LogbookDetailUiState(
    val isLoading: Boolean = true,
    val entry: LogbookEntry? = null,
    val subject: Subject? = null,
    val photoPreview: ImageBitmap? = null,
    val showDeleteConfirm: Boolean = false,
    val errorMessage: String? = null
)

sealed interface LogbookDetailEvent {
    data class NavigateToEdit(val subjectId: Long, val entryId: Long) : LogbookDetailEvent
    data class NavigateToPhotoViewer(val absolutePath: String) : LogbookDetailEvent
    data object NavigateBack : LogbookDetailEvent
    data class ShowMessage(val text: String) : LogbookDetailEvent
}
