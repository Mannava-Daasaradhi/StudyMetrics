package com.studytrack.india.domain.usecase.qr

import com.studytrack.india.domain.model.SubjectQrCode
import com.studytrack.india.domain.repository.SubjectQrCodeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetQrCodeForSubjectUseCase @Inject constructor(
    private val qrRepo: SubjectQrCodeRepository
) {
    operator fun invoke(subjectId: Long): Flow<SubjectQrCode?> =
        qrRepo.observeBySubject(subjectId)
}
