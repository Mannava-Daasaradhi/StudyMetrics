package com.studytrack.india.presentation.subject

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.domain.usecase.period.GetActivePeriodUseCase
import com.studytrack.india.domain.usecase.subject.DeleteSubjectUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubjectListViewModel @Inject constructor(
    getActivePeriod: GetActivePeriodUseCase,
    getAllSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val deleteSubject: DeleteSubjectUseCase
) : ViewModel() {

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val uiState: StateFlow<SubjectListUiState> = combine(
        getActivePeriod(),
        getAllSubjects()
    ) { activePeriod, subjects ->
        SubjectListUiState(
            isLoading = false,
            activePeriod = activePeriod,
            subjects = subjects
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SubjectListUiState(isLoading = true)
    )

    fun onDelete(subjectId: Long) {
        viewModelScope.launch {
            when (deleteSubject(subjectId)) {
                DeleteSubjectUseCase.Result.Success -> { }
                DeleteSubjectUseCase.Result.NotFound -> _errorMessage.value = "Subject no longer exists"
            }
        }
    }

    fun consumeError() { _errorMessage.value = null }
}
