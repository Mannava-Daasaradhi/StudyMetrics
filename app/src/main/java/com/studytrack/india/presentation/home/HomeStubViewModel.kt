package com.studytrack.india.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.model.StudySessionState
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.period.GetActivePeriodUseCase
import com.studytrack.india.domain.usecase.settings.GetAppSettingsUseCase
import com.studytrack.india.domain.usecase.study.CalculateDailyStudyMinutesUseCase
import com.studytrack.india.domain.usecase.study.ObserveStudySessionStateUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeStubViewModel @Inject constructor(
    private val getAppSettings: GetAppSettingsUseCase,
    private val getActivePeriod: GetActivePeriodUseCase,
    private val getAllSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val observeStudySessionState: ObserveStudySessionStateUseCase,
    private val calculateDailyStudyMinutes: CalculateDailyStudyMinutesUseCase,
    private val subjectRepo: SubjectRepository,
    private val clock: IndianClock
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeStubUiState(isLoading = true))
    val uiState: StateFlow<HomeStubUiState> = _uiState.asStateFlow()

    init {
        // Core data (settings + period + subjects)
        viewModelScope.launch {
            combine(
                getAppSettings(),
                getActivePeriod(),
                getAllSubjects()
            ) { settings, activePeriod, subjects ->
                Triple(settings, activePeriod, subjects)
            }.collectLatest { (settings, activePeriod, subjects) ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        settings = settings,
                        activePeriod = activePeriod,
                        subjectCount = subjects.size,
                        isMedical = settings?.studentProfile == StudentProfile.MEDICAL
                    )
                }
            }
        }
        // Study session state
        viewModelScope.launch {
            observeStudySessionState().collectLatest { sessionState ->
                val subjectName = sessionState.subjectId?.let {
                    runCatching { subjectRepo.getById(it)?.name }.getOrNull()
                }
                val nowMs = clock.now().toInstant().toEpochMilli()
                val elapsedMs = sessionState.elapsedMs(nowMs)
                _uiState.update {
                    it.copy(
                        studySessionState = sessionState,
                        studySessionSubjectName = subjectName,
                        studySessionElapsedMs = elapsedMs
                    )
                }
            }
        }
        // Daily study minutes
        viewModelScope.launch {
            calculateDailyStudyMinutes().collectLatest { minutes ->
                _uiState.update { it.copy(dailyStudyMinutes = minutes) }
            }
        }
        // 1s ticker to keep elapsed time live on the banner
        viewModelScope.launch {
            while (isActive) {
                val sessionState = _uiState.value.studySessionState
                if (sessionState is StudySessionState.Running) {
                    val nowMs = clock.now().toInstant().toEpochMilli()
                    _uiState.update { it.copy(studySessionElapsedMs = sessionState.elapsedMs(nowMs)) }
                }
                delay(1000L)
            }
        }
    }
}
