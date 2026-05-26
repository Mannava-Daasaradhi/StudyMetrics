package com.studytrack.india.presentation.qr

import com.studytrack.india.domain.usecase.qr.QrScanResult

data class QrScannerUiState(
    val cameraReady: Boolean = false,
    val isProcessing: Boolean = false,
    val lastResult: QrScanResult? = null,
    /** When non-null, the screen is in a 2-second cooldown freeze. */
    val cooldownUntilEpochMs: Long? = null,
    val torchOn: Boolean = false
) {
    val isInCooldown: Boolean
        get() = cooldownUntilEpochMs != null
}

sealed interface QrScannerEvent {
    data class ShowMessage(val text: String) : QrScannerEvent
    data class NavigateToAttendanceDetail(val subjectId: Long) : QrScannerEvent
}
