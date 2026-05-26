package com.studytrack.india.domain.usecase.qr

import com.studytrack.india.domain.model.SubjectQrCode
import com.studytrack.india.domain.repository.SubjectQrCodeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllQrCodesUseCase @Inject constructor(
    private val qrRepo: SubjectQrCodeRepository
) {
    operator fun invoke(): Flow<List<SubjectQrCode>> = qrRepo.observeAll()
}
