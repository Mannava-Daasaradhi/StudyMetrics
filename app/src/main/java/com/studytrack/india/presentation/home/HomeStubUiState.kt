package com.studytrack.india.presentation.home

import com.studytrack.india.core.model.StudySessionState
import com.studytrack.india.domain.model.AcademicPeriod
import com.studytrack.india.domain.model.AppSettings

data class HomeStubUiState(
    val isLoading: Boolean = true,
    val settings: AppSettings? = null,
    val activePeriod: AcademicPeriod? = null,
    val subjectCount: Int = 0,
    val isMedical: Boolean = false,
    val studySessionState: StudySessionState = StudySessionState.Idle,
    val studySessionElapsedMs: Long = 0L,
    val studySessionSubjectName: String? = null,
    val dailyStudyMinutes: Int = 0
)
