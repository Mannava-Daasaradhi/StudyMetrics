package com.studytrack.india.domain.usecase.qr

import com.studytrack.india.domain.model.SubjectQrCode

/**
 * Outcome of a CRUD operation on a SubjectQrCode (generate / rotate /
 * delete). Sealed so each call site enumerates every case at compile time.
 */
sealed interface QrSaveResult {
    data class Success(val code: SubjectQrCode) : QrSaveResult
    data object SubjectNotFound : QrSaveResult
    data object AlreadyGenerated : QrSaveResult        // GenerateQrCodeUseCase, idempotent path
    data object NotFound : QrSaveResult                // DeleteQrCodeUseCase when nothing to delete
    data class Error(val message: String) : QrSaveResult
}
