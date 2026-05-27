package com.studytrack.india.presentation.export

import com.studytrack.india.core.model.ExportFile
import com.studytrack.india.core.model.ExportType
import com.studytrack.india.core.model.StudentProfile
import java.time.LocalDate

data class ExportUiState(
    val studentProfile: StudentProfile = StudentProfile.ENGINEERING,
    val availableTypes: List<ExportType> = ExportType.entries.toList(),
    val recentExports: List<ExportFile> = emptyList(),
    val selectedType: ExportType? = null,
    val showDateRangePicker: Boolean = false,
    val pendingStart: LocalDate? = null,
    val pendingEnd: LocalDate? = null,
    val showLogbookWarning: Boolean = false,
    val isGenerating: Boolean = false,
    val generationLabel: String = "",
    val snackbarMessage: String? = null
)

sealed interface ExportEvent {
    data class Share(val file: ExportFile) : ExportEvent
    data class Open(val file: ExportFile) : ExportEvent
}
