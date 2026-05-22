package com.studytrack.india.domain.usecase.settings

import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.repository.AppSettingsRepository
import javax.inject.Inject

class UpdateStudentNameUseCase @Inject constructor(
    private val repo: AppSettingsRepository
) {
    suspend operator fun invoke(rawName: String) {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty()) return
        repo.updateStudentName(trimmed.take(AppSettings.MAX_STUDENT_NAME_LENGTH))
    }
}
