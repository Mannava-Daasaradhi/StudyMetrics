package com.studytrack.india.presentation.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.model.AttendanceSummary
import com.studytrack.india.domain.usecase.attendance.CalculatePillarAttendanceUseCase
import com.studytrack.india.domain.usecase.attendance.CalculateSubjectAttendanceUseCase
import com.studytrack.india.domain.usecase.period.GetActivePeriodUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AttendanceSummaryViewModel @Inject constructor(
    private val getActivePeriod: GetActivePeriodUseCase,
    private val getAllSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val calculateSubjectAttendance: CalculateSubjectAttendanceUseCase,
    private val calculatePillarAttendance: CalculatePillarAttendanceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AttendanceSummaryUiState(isLoading = true))
    val uiState: StateFlow<AttendanceSummaryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getActivePeriod().collectLatest { period ->
                if (period == null) {
                    _uiState.value = AttendanceSummaryUiState(isLoading = false, activePeriod = null)
                    return@collectLatest
                }
                val isMedical = period.profileType == StudentProfile.MEDICAL
                _uiState.value = AttendanceSummaryUiState(isLoading = true, activePeriod = period, isMedical = isMedical)
                recompute(isMedical)
            }
        }
        viewModelScope.launch {
            getAllSubjects().collectLatest {
                val current = _uiState.value
                if (current.activePeriod != null) {
                    recompute(current.isMedical)
                }
            }
        }
    }

    private suspend fun recompute(isMedical: Boolean) {
        try {
            val subjects = getAllSubjects().first()
            val summaries = mutableListOf<AttendanceSummary>()
            for (subject in subjects) {
                calculateSubjectAttendance(subject.id)?.let { summaries.add(it) }
            }
            val pillars = if (isMedical) calculatePillarAttendance() else emptyList()
            val current = _uiState.value
            _uiState.value = current.copy(
                isLoading = false,
                subjects = summaries,
                pillars = pillars,
                errorMessage = null
            )
        } catch (t: Throwable) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorMessage = t.message ?: "Failed to load attendance"
            )
        }
    }

    fun consumeError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
