package com.studytrack.india.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.domain.usecase.period.GetActivePeriodUseCase
import com.studytrack.india.domain.usecase.settings.GetAppSettingsUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeStubViewModel @Inject constructor(
    getAppSettings: GetAppSettingsUseCase,
    getActivePeriod: GetActivePeriodUseCase,
    getAllSubjects: GetAllSubjectsForActivePeriodUseCase
) : ViewModel() {

    val uiState: StateFlow<HomeStubUiState> = combine(
        getAppSettings(),
        getActivePeriod(),
        getAllSubjects()
    ) { settings, activePeriod, subjects ->
        HomeStubUiState(
            isLoading = false,
            settings = settings,
            activePeriod = activePeriod,
            subjectCount = subjects.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeStubUiState(isLoading = true)
    )
}
