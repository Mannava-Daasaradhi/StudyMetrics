package com.studytrack.india.presentation.backup

import android.net.Uri
import com.studytrack.india.core.model.RestoreReadiness

enum class RestoreFlowStep {
    PICK_FILE, ENTER_PASSWORD, PREVIEWING, CONFIRMING, APPLYING, SUCCESS, ERROR
}

data class RestoreFlowUiState(
    val step: RestoreFlowStep = RestoreFlowStep.PICK_FILE,
    val selectedUri: Uri? = null,
    val stagedFilePath: String? = null,
    val password: String = "",
    val readiness: RestoreReadiness? = null,
    val errorMessage: String? = null
)
