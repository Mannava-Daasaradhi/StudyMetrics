package com.studytrack.india.presentation.settings

import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.model.AcademicPeriod
import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.model.GeofenceLocation

data class SettingsUiState(
    val isLoading: Boolean = true,
    val settings: AppSettings? = null,
    val activePeriod: AcademicPeriod? = null,
    /** The single campus-wide geofence (null = not set). */
    val campus: GeofenceLocation? = null
) {
    val isMedical: Boolean get() = settings?.studentProfile == StudentProfile.MEDICAL
    val activePeriodDisplay: String get() = activePeriod?.name ?: "None"
}
