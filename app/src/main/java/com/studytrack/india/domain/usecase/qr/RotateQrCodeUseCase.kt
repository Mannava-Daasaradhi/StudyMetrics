package com.studytrack.india.domain.usecase.qr

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.QrConstants
import com.studytrack.india.domain.model.SubjectQrCode
import com.studytrack.india.domain.repository.SubjectQrCodeRepository
import com.studytrack.india.domain.repository.SubjectRepository
import java.security.SecureRandom
import javax.inject.Inject

/**
 * Always replaces the existing code with a freshly-generated one. If no
 * row exists, behaves like [GenerateQrCodeUseCase].
 *
 * Preserves `createdAt`; updates `rotatedAt`. This lets the UI show
 * "Original: <date>, last rotated: <date>".
 */
class RotateQrCodeUseCase @Inject constructor(
    private val qrRepo: SubjectQrCodeRepository,
    private val subjectRepo: SubjectRepository,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    private val rng = SecureRandom()

    suspend operator fun invoke(subjectId: Long): QrSaveResult {
        val subject = subjectRepo.getById(subjectId)
            ?: return QrSaveResult.SubjectNotFound

        return try {
            val now = clock.toEpochMillis(clock.currentDateTime())
            val existing = qrRepo.getBySubject(subject.id)
            val freshCode = randomCode()
            val toSave = SubjectQrCode(
                id = existing?.id ?: 0L,
                subjectId = subject.id,
                code = freshCode,
                rotatedAt = now,
                createdAt = existing?.createdAt ?: now
            )
            qrRepo.upsert(toSave)
            val persisted = qrRepo.getBySubject(subject.id)
                ?: return QrSaveResult.Error("Re-read after rotate returned null")
            QrSaveResult.Success(persisted)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "RotateQrCodeUseCase")
            QrSaveResult.Error(t.message ?: "Unknown error rotating QR code")
        }
    }

    private fun randomCode(): String {
        val alphabet = QrConstants.CODE_ALPHABET
        val builder = StringBuilder(QrConstants.CODE_LENGTH)
        repeat(QrConstants.CODE_LENGTH) {
            builder.append(alphabet[rng.nextInt(alphabet.length)])
        }
        return builder.toString()
    }
}
