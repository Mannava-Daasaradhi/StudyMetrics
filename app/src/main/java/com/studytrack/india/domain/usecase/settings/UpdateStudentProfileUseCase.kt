package com.studytrack.india.domain.usecase.settings

import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.repository.AppSettingsRepository
import javax.inject.Inject

class UpdateStudentProfileUseCase @Inject constructor(
    private val repo: AppSettingsRepository
) {
    suspend operator fun invoke(profile: StudentProfile) = repo.updateStudentProfile(profile)
}
