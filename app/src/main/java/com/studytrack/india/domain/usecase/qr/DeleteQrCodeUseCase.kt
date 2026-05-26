package com.studytrack.india.domain.usecase.qr

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.domain.repository.SubjectQrCodeRepository
import javax.inject.Inject

class DeleteQrCodeUseCase @Inject constructor(
    private val qrRepo: SubjectQrCodeRepository,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(subjectId: Long): QrSaveResult {
        return try {
            val existing = qrRepo.getBySubject(subjectId)
                ?: return QrSaveResult.NotFound
            qrRepo.deleteBySubject(subjectId)
            QrSaveResult.Success(existing)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "DeleteQrCodeUseCase")
            QrSaveResult.Error(t.message ?: "Unknown error deleting QR code")
        }
    }
}
