package com.studytrack.india.presentation.logbook

import androidx.compose.ui.graphics.ImageBitmap
import com.studytrack.india.core.model.CaseType
import com.studytrack.india.core.model.LogEntryType
import com.studytrack.india.domain.model.Subject
import java.time.LocalDate

data class LogbookEditUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val subject: Subject? = null,
    val date: LocalDate = LocalDate.EPOCH,
    val logEntryType: LogEntryType = LogEntryType.CASE,
    val caseType: CaseType = CaseType.IPD,
    val patientInitials: String = "",
    val diagnosis: String = "",
    val procedureName: String = "",
    val caseNotes: String = "",
    val facultyName: String = "",
    val draftAbsolutePath: String? = null,
    val draftContentUri: String? = null,
    val committedAbsolutePath: String? = null,
    val photoThumbnail: ImageBitmap? = null,
    val pendingPhotoRemoval: Boolean = false,
    val patientInitialsError: String? = null,
    val diagnosisError: String? = null,
    val procedureNameError: String? = null,
    val caseNotesError: String? = null,
    val facultyNameError: String? = null,
    val dateError: String? = null,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

sealed interface LogbookEditEvent {
    data object NavigateBack : LogbookEditEvent
    data class ShowMessage(val text: String) : LogbookEditEvent
    data class LaunchCamera(val outputUri: String) : LogbookEditEvent
}
