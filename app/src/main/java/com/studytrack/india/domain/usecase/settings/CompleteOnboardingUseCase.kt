package com.studytrack.india.domain.usecase.settings

import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.repository.AppSettingsRepository
import javax.inject.Inject

class CompleteOnboardingUseCase @Inject constructor(
    private val repo: AppSettingsRepository
) {
    suspend operator fun invoke(profile: StudentProfile, rawName: String): Result {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty()) return Result.BlankName
        val safeName = trimmed.take(AppSettings.MAX_STUDENT_NAME_LENGTH)
        repo.create(AppSettings.defaults(profile, safeName))
        return Result.Success
    }

    sealed interface Result {
        data object Success : Result
        data object BlankName : Result
    }
}
