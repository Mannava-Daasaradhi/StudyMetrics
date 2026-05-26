package com.studytrack.india.presentation.attendance

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.core.model.MarkedSource
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.AttendanceRecord
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.ClinicalPostingRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.attendance.AttendanceSaveResult
import com.studytrack.india.domain.usecase.attendance.MarkAttendanceUseCase
import com.studytrack.india.domain.usecase.attendance.UpdateAttendanceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class AttendanceRecordEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val subjectRepo: SubjectRepository,
    private val slotRepo: ClassSlotRepository,
    private val postingRepo: ClinicalPostingRepository,
    private val attendanceRepo: AttendanceRecordRepository,
    private val periodRepo: AcademicPeriodRepository,
    private val markAttendance: MarkAttendanceUseCase,
    private val updateAttendance: UpdateAttendanceUseCase,
    private val clock: IndianClock
) : ViewModel() {

    private val subjectIdArg: Long = savedStateHandle.get<Long>(ARG_SUBJECT_ID) ?: -1L
    private val recordIdArg: Long = savedStateHandle.get<Long>(ARG_RECORD_ID) ?: NEW_RECORD_SENTINEL
    private val isEditingFlag: Boolean = recordIdArg != NEW_RECORD_SENTINEL

    private val _uiState = MutableStateFlow(AttendanceRecordEditUiState(isLoading = true, isEditing = isEditingFlag))
    val uiState: StateFlow<AttendanceRecordEditUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AttendanceRecordEditEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<AttendanceRecordEditEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            val subject = if (subjectIdArg != -1L) subjectRepo.getById(subjectIdArg) else null
            if (subject == null) {
                _events.tryEmit(AttendanceRecordEditEvent.SubjectNotFound)
                return@launch
            }
            val slots = slotRepo.observeBySubject(subject.id).first()
            val postings = postingRepo.observeBySubject(subject.id).first()

            if (isEditingFlag) {
                val existing = attendanceRepo.getById(recordIdArg)
                if (existing == null) {
                    _events.tryEmit(AttendanceRecordEditEvent.NotFound)
                    return@launch
                }
                _uiState.value = AttendanceRecordEditUiState(
                    isLoading = false,
                    isEditing = true,
                    subject = subject,
                    availableSlots = slots,
                    availablePostings = postings,
                    date = existing.date,
                    selectedSlotId = existing.slotId,
                    selectedPostingId = existing.postingId,
                    status = existing.status,
                    hoursText = existing.hoursAttended?.toString() ?: "",
                    notes = existing.notes ?: ""
                )
            } else {
                val datePreset = savedStateHandle.get<String>(ARG_DATE_PRESET)
                    ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                _uiState.value = AttendanceRecordEditUiState(
                    isLoading = false,
                    isEditing = false,
                    subject = subject,
                    availableSlots = slots,
                    availablePostings = postings,
                    date = datePreset ?: clock.today(),
                    status = AttendanceStatus.PRESENT
                )
            }
        }
    }

    fun onDateChange(date: LocalDate) {
        _uiState.update { it.copy(date = date, dateError = null) }
    }

    fun onSlotChange(slotId: Long?) {
        _uiState.update { it.copy(selectedSlotId = slotId, selectedPostingId = null, linkError = null, hoursError = null) }
    }

    fun onPostingChange(postingId: Long?) {
        _uiState.update { it.copy(selectedPostingId = postingId, selectedSlotId = null, linkError = null) }
    }

    fun onStatusChange(status: AttendanceStatus) {
        _uiState.update { it.copy(status = status, hoursError = null) }
    }

    fun onHoursChange(value: String) {
        val filtered = value.filter { it.isDigit() }.take(2)
        _uiState.update { it.copy(hoursText = filtered, hoursError = null) }
    }

    fun onNotesChange(value: String) {
        _uiState.update { it.copy(notes = value.take(AttendanceRecord.MAX_NOTES_LENGTH)) }
    }

    fun onSave() {
        val state = _uiState.value
        val date = state.date ?: run {
            _uiState.update { it.copy(dateError = "Pick a date") }
            return
        }
        _uiState.update { it.copy(isSubmitting = true, generalError = null, hoursError = null) }
        viewModelScope.launch {
            val hours = state.hoursText.toIntOrNull()
            val result: AttendanceSaveResult = if (isEditingFlag) {
                updateAttendance(recordIdArg, state.status, hours, state.notes.takeIf { it.isNotBlank() })
            } else {
                markAttendance(
                    subjectId = state.subject!!.id,
                    date = date,
                    slotId = state.selectedSlotId,
                    postingId = state.selectedPostingId,
                    status = state.status,
                    hoursAttended = hours,
                    markedSource = MarkedSource.MANUAL,
                    notes = state.notes.takeIf { it.isNotBlank() }
                )
            }
            applyResult(result)
        }
    }

    private fun applyResult(result: AttendanceSaveResult) {
        when (result) {
            is AttendanceSaveResult.Success -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(AttendanceRecordEditEvent.Saved)
            }
            AttendanceSaveResult.SubjectNotFound -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(AttendanceRecordEditEvent.SubjectNotFound)
            }
            AttendanceSaveResult.NotFound -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(AttendanceRecordEditEvent.NotFound)
            }
            AttendanceSaveResult.HoursRequired ->
                _uiState.update { it.copy(isSubmitting = false, hoursError = "Hours attended is required for posting records") }
            AttendanceSaveResult.HoursForbidden ->
                _uiState.update { it.copy(isSubmitting = false, hoursError = "Hours only apply to posting records") }
            AttendanceSaveResult.InvalidHours ->
                _uiState.update { it.copy(isSubmitting = false, hoursError = "Hours must be 0–24") }
            AttendanceSaveResult.DuplicateRecord ->
                _uiState.update { it.copy(isSubmitting = false, generalError = "This slot already has a record for this date") }
            AttendanceSaveResult.DateOutOfPeriod ->
                _uiState.update { it.copy(isSubmitting = false, dateError = "Date is outside the academic period") }
            AttendanceSaveResult.ExclusivityViolation ->
                _uiState.update { it.copy(isSubmitting = false, linkError = "Select either a slot or a posting, not both") }
            AttendanceSaveResult.SlotMismatch, AttendanceSaveResult.PostingMismatch ->
                _uiState.update { it.copy(isSubmitting = false, generalError = "Invalid slot or posting for this subject") }
            is AttendanceSaveResult.Error ->
                _uiState.update { it.copy(isSubmitting = false, generalError = result.message) }
        }
    }

    companion object {
        const val ARG_SUBJECT_ID: String = "subjectId"
        const val ARG_RECORD_ID: String = "recordId"
        const val ARG_DATE_PRESET: String = "datePreset"
        const val NEW_RECORD_SENTINEL: Long = -1L
    }
}
