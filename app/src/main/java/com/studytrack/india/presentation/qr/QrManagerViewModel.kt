package com.studytrack.india.presentation.qr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.domain.usecase.qr.GetAllQrCodesUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QrManagerViewModel @Inject constructor(
    private val getActiveSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val getAllCodes: GetAllQrCodesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(QrManagerUiState())
    val state: StateFlow<QrManagerUiState> = _state.asStateFlow()

    private val _events = Channel<QrManagerEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            combine(getActiveSubjects(), getAllCodes()) { subjects, codes ->
                val codesBySubject = codes.associateBy { it.subjectId }
                val rows = subjects.map { s ->
                    val code = codesBySubject[s.id]
                    SubjectQrRow(
                        subject = s,
                        hasCode = code != null,
                        rotatedAtMillis = code?.rotatedAt
                    )
                }
                QrManagerUiState(
                    isLoading = false,
                    rows = rows,
                    emptyStateMessage = if (subjects.isEmpty())
                        "No subjects in the active academic period yet"
                    else null
                )
            }.collect { fresh -> _state.value = fresh }
        }
    }
}
