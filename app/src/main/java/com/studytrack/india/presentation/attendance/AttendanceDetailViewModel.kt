package com.studytrack.india.presentation.attendance

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.domain.usecase.attendance.CalculateSubjectAttendanceUseCase
import com.studytrack.india.domain.usecase.attendance.DeleteAttendanceUseCase
import com.studytrack.india.domain.usecase.attendance.GetAttendanceForSubjectUseCase
import com.studytrack.india.domain.repository.SubjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AttendanceDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val subjectRepo: SubjectRepository,
    private val getAttendance: GetAttendanceForSubjectUseCase,
    private val calculateAttendance: CalculateSubjectAttendanceUseCase,
    private val deleteAttendance: DeleteAttendanceUseCase
) : ViewModel() {

    private val subjectIdArg: Long = savedStateHandle.get<Long>(ARG_SUBJECT_ID) ?: -1L

    private val _uiState = MutableStateFlow(AttendanceDetailUiState(isLoading = true))
    val uiState: StateFlow<AttendanceDetailUiState> = _uiState.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        viewModelScope.launch {
            val subject = subjectRepo.getById(subjectIdArg)
            if (subject == null) {
                _uiState.value = AttendanceDetailUiState(isLoading = false, notFound = true)
                return@launch
            }
            _uiState.value = _uiState.value.copy(subject = subject)
            getAttendance(subjectIdArg).collectLatest { records ->
                val summary = calculateAttendance(subjectIdArg)
                _uiState.value = AttendanceDetailUiState(
                    isLoading = false,
                    subject = subject,
                    summary = summary,
                    records = records
                )
            }
        }
    }

    fun onDeleteRecord(recordId: Long) {
        viewModelScope.launch {
            when (deleteAttendance(recordId)) {
                DeleteAttendanceUseCase.Result.Success -> { }
                DeleteAttendanceUseCase.Result.NotFound ->
                    _errorMessage.value = "Record no longer exists"
            }
        }
    }

    fun consumeError() { _errorMessage.value = null }

    companion object {
        const val ARG_SUBJECT_ID: String = "subjectId"
    }
}
