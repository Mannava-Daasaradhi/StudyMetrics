package com.studytrack.india.presentation.quickmark

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.core.model.MarkedSource
import com.studytrack.india.core.notification.NotificationHelper
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.attendance.AttendanceSaveResult
import com.studytrack.india.domain.usecase.attendance.MarkAttendanceUseCase
import com.studytrack.india.presentation.navigation.Destinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class QuickMarkViewModel @Inject constructor(
    private val slotRepo: ClassSlotRepository,
    private val subjectRepo: SubjectRepository,
    private val attendanceRepo: AttendanceRecordRepository,
    private val markAttendance: MarkAttendanceUseCase,
    private val notifications: NotificationHelper,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter,
    savedState: SavedStateHandle
) : ViewModel() {

    private val slotId: Long = savedState[Destinations.QuickMark.ARG_SLOT_ID] ?: 0L
    private val dateStr: String = savedState[Destinations.QuickMark.ARG_DATE] ?: ""

    private val _state = MutableStateFlow(QuickMarkUiState())
    val state: StateFlow<QuickMarkUiState> = _state.asStateFlow()

    private val _events = Channel<QuickMarkEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    init {
        viewModelScope.launch {
            try {
                val date = LocalDate.parse(dateStr)
                val slot = slotRepo.getById(slotId)
                if (slot == null) {
                    _state.value = QuickMarkUiState(
                        isLoading = false,
                        errorMessage = "Slot not found (id=$slotId)"
                    )
                    return@launch
                }
                val subject = subjectRepo.getById(slot.subjectId)
                if (subject == null) {
                    _state.value = QuickMarkUiState(
                        isLoading = false,
                        errorMessage = "Subject not found (id=${slot.subjectId})"
                    )
                    return@launch
                }
                val existing = attendanceRepo.findExisting(
                    subjectId = subject.id,
                    date = date,
                    slotId = slot.id,
                    postingId = null
                )
                _state.value = QuickMarkUiState(
                    isLoading = false,
                    subject = subject,
                    slot = slot,
                    date = date,
                    alreadyMarked = existing != null
                )
                // Cancel the system-tray notification — user is now on the screen.
                notifications.cancelAttendancePrompt(slotId, date)
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "QuickMarkViewModel.init")
                _state.value = QuickMarkUiState(
                    isLoading = false,
                    errorMessage = t.message ?: "Could not load"
                )
            }
        }
    }

    fun onStatusSelected(status: AttendanceStatus) {
        _state.update { it.copy(selectedStatus = status) }
    }

    fun onSave() {
        val s = _state.value
        val subject = s.subject ?: return
        val slot = s.slot ?: return
        val date = s.date ?: return
        if (s.isSubmitting || s.alreadyMarked) return

        _state.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val now = clock.currentTime()
            val notes = "Marked from auto-prompt at ${now.format(timeFormatter)}"
            val result = markAttendance(
                subjectId = subject.id,
                date = date,
                slotId = slot.id,
                postingId = null,
                status = s.selectedStatus,
                hoursAttended = null,
                markedSource = MarkedSource.AUTO_PROMPT,
                notes = notes
            )
            _state.update { it.copy(isSubmitting = false) }
            val message = when (result) {
                is AttendanceSaveResult.Success -> {
                    _events.trySend(QuickMarkEvent.NavigateBack)
                    "Marked ${s.selectedStatus.name.lowercase()}"
                }
                AttendanceSaveResult.DuplicateRecord -> "Already marked for this slot today"
                AttendanceSaveResult.DateOutOfPeriod -> "Date is outside the active period"
                AttendanceSaveResult.SlotMismatch -> "Slot does not belong to this subject"
                AttendanceSaveResult.SubjectNotFound -> "Subject was deleted"
                AttendanceSaveResult.ExclusivityViolation -> "Internal error: exclusivity"
                AttendanceSaveResult.HoursRequired -> "Hours are required"
                AttendanceSaveResult.HoursForbidden -> "Hours are not allowed here"
                AttendanceSaveResult.InvalidHours -> "Invalid hours"
                AttendanceSaveResult.NotFound -> "Record not found"
                AttendanceSaveResult.PostingMismatch -> "Posting/subject mismatch"
                is AttendanceSaveResult.Error -> "Could not save: ${result.message}"
            }
            _events.trySend(QuickMarkEvent.ShowMessage(message))
        }
    }
}
