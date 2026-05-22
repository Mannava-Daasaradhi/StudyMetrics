package com.studytrack.india.domain.usecase.settings

import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.repository.AppSettingsRepository
import javax.inject.Inject

class UpdateAttendanceThresholdUseCase @Inject constructor(
    private val repo: AppSettingsRepository
) {
    suspend operator fun invoke(threshold: Float) {
        val clamped = threshold.coerceIn(
            AppSettings.MIN_ATTENDANCE_THRESHOLD,
            AppSettings.MAX_ATTENDANCE_THRESHOLD
        )
        repo.updateAttendanceThreshold(clamped)
    }
}
