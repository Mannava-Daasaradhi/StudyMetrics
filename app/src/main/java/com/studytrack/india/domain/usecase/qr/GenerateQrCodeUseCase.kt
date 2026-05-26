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
 * Generates a code for [subjectId] iff one is not already configured.
 *
 * Idempotent — calling twice never mutates state. To force a new code use
 * [RotateQrCodeUseCase].
 *
 * Why SecureRandom not Random: codes are a shared secret; if leaked, anyone
 * who knows them can fake attendance. SecureRandom uses /dev/urandom on
 * Android — sufficient for this scale.
 */
class GenerateQrCodeUseCase @Inject constructor(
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
            val existing = qrRepo.getBySubject(subject.id)
            if (existing != null) {
                return QrSaveResult.Success(existing)
            }
            val now = clock.toEpochMillis(clock.currentDateTime())
            val freshCode = randomCode()
            val newRowId = qrRepo.upsert(
                SubjectQrCode(
                    id = 0L,
                    subjectId = subject.id,
                    code = freshCode,
                    rotatedAt = now,
                    createdAt = now
                )
            )
            val persisted = qrRepo.getBySubject(subject.id)
                ?: return QrSaveResult.Error("Re-read after upsert returned null (rowId=$newRowId)")
            QrSaveResult.Success(persisted)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "GenerateQrCodeUseCase")
            QrSaveResult.Error(t.message ?: "Unknown error generating QR code")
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
