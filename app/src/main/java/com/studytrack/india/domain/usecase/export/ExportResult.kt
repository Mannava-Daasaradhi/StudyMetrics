package com.studytrack.india.domain.usecase.export

import com.studytrack.india.core.model.ExportFile

sealed interface ExportResult {
    data class Success(val file: ExportFile) : ExportResult
    data object NoActivePeriod : ExportResult
    data object NoData : ExportResult
    data object InvalidRange : ExportResult
    data object NotMedical : ExportResult
    data object StorageFull : ExportResult
    data object WriteFailed : ExportResult
    data class Error(val message: String) : ExportResult
}
