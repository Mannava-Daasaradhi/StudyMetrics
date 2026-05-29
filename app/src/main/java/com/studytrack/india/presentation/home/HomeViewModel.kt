package com.studytrack.india.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.model.StudySessionState
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import com.studytrack.india.domain.repository.LogbookEntryRepository
import com.studytrack.india.domain.usecase.attendance.CalculatePillarAttendanceUseCase
import com.studytrack.india.domain.usecase.attendance.CalculateSubjectAttendanceUseCase
import com.studytrack.india.domain.usecase.home.CalculateAtRiskCountUseCase
import com.studytrack.india.domain.usecase.home.CheckBatteryOptimizationUseCase
import com.studytrack.india.domain.usecase.home.ObserveTodayScheduleUseCase
import com.studytrack.india.domain.usecase.home.ObserveUpcomingIasUseCase
import com.studytrack.india.domain.usecase.study.CalculateDailyStudyMinutesUseCase
import com.studytrack.india.domain.usecase.study.ObserveStudySessionStateUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val appSettings: AppSettingsRepository,
    private val getActiveSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val attendanceRepo: AttendanceRecordRepository,
    private val observeSchedule: ObserveTodayScheduleUseCase,
    private val observeUpcomingIas: ObserveUpcomingIasUseCase,
    private val calcAtRisk: CalculateAtRiskCountUseCase,
    private val calcDailyStudyMinutes: CalculateDailyStudyMinutesUseCase,
    private val observeSessionState: ObserveStudySessionStateUseCase,
    private val calcSubjectAttendance: CalculateSubjectAttendanceUseCase,
    private val calcPillarAttendance: CalculatePillarAttendanceUseCase,
    private val logbookRepo: LogbookEntryRepository,
    private val checkBattery: CheckBatteryOptimizationUseCase,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            try {
                val settings = appSettings.observe().first() ?: return@launch
                _state.update {
                    it.copy(
                        studentProfile = settings.studentProfile,
                        greetingName = when (settings.studentProfile) {
                            StudentProfile.MEDICAL -> "Doctor-to-be"
                            else -> "Engineer-to-be"
                        },
                        batteryStatus = checkBattery()
                    )
                }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "HomeViewModel.init.settings")
            }
        }

        // Subjects + per-subject summaries + logbook counts.
        // Why combine(): recompute per-subject attendance % whenever subjects OR any
        // attendance record changes, so the Home subject grid stays fresh after marking
        // attendance (previously recomputed only when the subjects list itself changed).
        viewModelScope.launch {
            try {
                combine(getActiveSubjects(), attendanceRepo.observeAll()) { subjects, _ -> subjects }
                    .collectLatest { subjects ->
                    _state.update { it.copy(subjects = subjects, isLoading = false) }
                    val summaries = mutableMapOf<Long, com.studytrack.india.domain.model.AttendanceSummary>()
                    val counts = mutableMapOf<Long, Int>()
                    subjects.forEach { subj ->
                        runCatching { calcSubjectAttendance(subj.id) }.getOrNull()
                            ?.let { summaries[subj.id] = it }
                        if (_state.value.studentProfile == StudentProfile.MEDICAL) {
                            runCatching { logbookRepo.observeCountBySubject(subj.id).first() }
                                .getOrNull()?.let { counts[subj.id] = it }
                        }
                    }
                    _state.update {
                        it.copy(subjectSummaries = summaries, subjectLogbookCounts = counts)
                    }
                }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "HomeViewModel.subjects")
            }
        }

        // Today schedule
        viewModelScope.launch {
            observeSchedule().collectLatest { items ->
                _state.update { it.copy(todaySchedule = items) }
            }
        }

        // Upcoming IAs
        viewModelScope.launch {
            observeUpcomingIas().collectLatest { ias ->
                _state.update { it.copy(upcomingIas = ias) }
            }
        }

        // At-risk count
        viewModelScope.launch {
            calcAtRisk().collectLatest { count ->
                _state.update { it.copy(atRiskCount = count) }
            }
        }

        // Daily study minutes
        viewModelScope.launch {
            calcDailyStudyMinutes().collectLatest { m ->
                _state.update { it.copy(dailyStudyMinutes = m) }
            }
        }

        // Pillar progress (medical-only, re-poll every 60s)
        viewModelScope.launch {
            try {
                while (isActive) {
                    val profile = _state.value.studentProfile
                    if (profile == StudentProfile.MEDICAL) {
                        val pillars = runCatching { calcPillarAttendance() }.getOrNull()
                            ?: emptyList()
                        _state.update { it.copy(pillarSummaries = pillars) }
                    }
                    delay(60_000L)
                }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "HomeViewModel.pillarProgress")
            }
        }

        // Session state
        viewModelScope.launch {
            observeSessionState().collectLatest { st ->
                _state.update { it.copy(sessionState = st) }
            }
        }
        // 1-second elapsed ticker
        viewModelScope.launch {
            while (isActive) {
                val live = _state.value.sessionState
                if (live is StudySessionState.Running) {
                    val nowMs = clock.now().toInstant().toEpochMilli()
                    _state.update { it.copy(sessionElapsedMs = live.elapsedMs(nowMs)) }
                } else if (live is StudySessionState.Paused) {
                    val nowMs = clock.now().toInstant().toEpochMilli()
                    _state.update { it.copy(sessionElapsedMs = live.elapsedMs(nowMs)) }
                }
                delay(1000L)
            }
        }
    }

    fun onDismissBatteryBanner() {
        _state.update { it.copy(batteryBannerDismissed = true) }
    }

    fun onOpenBatteryWalkthrough() {
        _events.trySend(HomeEvent.NavigateToBatteryWalkthrough)
    }

    fun onSubjectClick(subjectId: Long) =
        _events.trySend(HomeEvent.NavigateToSubjectDetail(subjectId))

    fun onResumeSession() = _events.trySend(HomeEvent.NavigateToStudySession)
    fun onStartStudySession() = _events.trySend(HomeEvent.NavigateToStudySession)
    fun onStudyHistory() = _events.trySend(HomeEvent.NavigateToStudyHistory)
    fun onAttendanceSummary() = _events.trySend(HomeEvent.NavigateToAttendanceSummary)
    fun onSubjects() = _events.trySend(HomeEvent.NavigateToSubjectList)
    fun onScanQr() = _events.trySend(HomeEvent.NavigateToScanQr)
    fun onLogbook() = _events.trySend(HomeEvent.NavigateToLogbookList)
    fun onHolidays() = _events.trySend(HomeEvent.NavigateToHolidays)
    fun onPeriods() = _events.trySend(HomeEvent.NavigateToPeriods)
    fun onSettings() = _events.trySend(HomeEvent.NavigateToSettings)
}
