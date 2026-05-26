package com.studytrack.india.presentation.qr

import android.graphics.Bitmap
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.model.SubjectQrCode

data class QrViewUiState(
    val isLoading: Boolean = true,
    val subject: Subject? = null,
    val qrCode: SubjectQrCode? = null,
    val bitmap: Bitmap? = null,
    val errorMessage: String? = null,
    val isRotating: Boolean = false
)

sealed interface QrViewEvent {
    data class ShowMessage(val text: String) : QrViewEvent
    data class ShareBitmapFile(val absolutePath: String) : QrViewEvent
}
