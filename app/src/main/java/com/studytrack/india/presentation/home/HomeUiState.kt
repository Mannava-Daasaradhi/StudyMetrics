package com.studytrack.india.presentation.home

import com.studytrack.india.core.model.BatteryOptimizationStatus
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.model.StudySessionState
import com.studytrack.india.core.model.TodayScheduleItem
import com.studytrack.india.core.model.UpcomingIa
import com.studytrack.india.domain.model.AttendanceSummary
import com.studytrack.india.domain.model.PillarSummary
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.usecase.attendance.CurrentClass

data class HomeUiState(
    val isLoading: Boolean = true,
    val studentProfile: StudentProfile = StudentProfile.ENGINEERING,
    val hasActivePeriod: Boolean = true,
    val greetingName: String = "",
    val dailyStudyMinutes: Int = 0,
    val atRiskCount: Int = 0,
    val upcomingIas: List<UpcomingIa> = emptyList(),
    val todaySchedule: List<TodayScheduleItem> = emptyList(),
    val pillarSummaries: List<PillarSummary> = emptyList(),
    val subjects: List<Subject> = emptyList(),
    val subjectSummaries: Map<Long, AttendanceSummary> = emptyMap(),
    val subjectLogbookCounts: Map<Long, Int> = emptyMap(),
    val sessionState: StudySessionState = StudySessionState.Idle,
    val sessionElapsedMs: Long = 0L,
    val batteryStatus: BatteryOptimizationStatus = BatteryOptimizationStatus.UNKNOWN,
    val batteryBannerDismissed: Boolean = false,
    // Manual attendance: when several classes overlap the window, ask the user to pick one.
    val markChoices: List<CurrentClass> = emptyList(),
    // Confirm dialog for the "mark all today's classes" batch action.
    val showMarkAllConfirm: Boolean = false,
    val errorMessage: String? = null
)

sealed interface HomeEvent {
    data object NavigateToBatteryWalkthrough : HomeEvent
    data class NavigateToSubjectDetail(val subjectId: Long) : HomeEvent
    data object NavigateToStudySession : HomeEvent
    data object NavigateToStudyHistory : HomeEvent
    data object NavigateToAttendanceSummary : HomeEvent
    data object NavigateToSubjectList : HomeEvent
    data object NavigateToScanQr : HomeEvent
    data object NavigateToLogbookList : HomeEvent
    data object NavigateToHolidays : HomeEvent
    data object NavigateToPeriods : HomeEvent
    data object NavigateToSettings : HomeEvent
    data class ShowMessage(val text: String) : HomeEvent
}
