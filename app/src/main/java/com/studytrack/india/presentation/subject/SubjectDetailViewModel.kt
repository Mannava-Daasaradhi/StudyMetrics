package com.studytrack.india.presentation.subject

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.ClinicalPostingRepository
import com.studytrack.india.domain.repository.GeofenceLocationRepository
import com.studytrack.india.domain.repository.LogbookEntryRepository
import com.studytrack.india.domain.repository.SubjectQrCodeRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.attendance.CalculatePostingProgressUseCase
import com.studytrack.india.domain.usecase.attendance.CalculateSubjectAttendanceUseCase
import com.studytrack.india.domain.usecase.study.CalculateSubjectStudyMinutesUseCase
import com.studytrack.india.domain.usecase.subject.DeleteSubjectUseCase
import com.studytrack.india.presentation.navigation.Destinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubjectDetailViewModel @Inject constructor(
    private val subjectRepo: SubjectRepository,
    private val slotRepo: ClassSlotRepository,
    private val attendanceRepo: AttendanceRecordRepository,
    private val postingRepo: ClinicalPostingRepository,
    private val geofenceRepo: GeofenceLocationRepository,
    private val qrRepo: SubjectQrCodeRepository,
    private val logbookRepo: LogbookEntryRepository,
    private val appSettings: AppSettingsRepository,
    private val calcAttendance: CalculateSubjectAttendanceUseCase,
    private val calcPostingProgress: CalculatePostingProgressUseCase,
    private val calcStudyMinutes: CalculateSubjectStudyMinutesUseCase,
    private val deleteSubject: DeleteSubjectUseCase,
    private val crashReporter: CrashReporter,
    savedState: SavedStateHandle
) : ViewModel() {

    private val subjectId: Long = savedState[Destinations.SubjectDetail.ARG_SUBJECT_ID] ?: -1L

    private val _state = MutableStateFlow(SubjectDetailUiState())
    val state: StateFlow<SubjectDetailUiState> = _state.asStateFlow()

    private val _events = Channel<SubjectDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            try {
                val settings = appSettings.observe().first() ?: return@launch
                _state.update { it.copy(studentProfile = settings.studentProfile) }
            } catch (_: Throwable) {}
        }

        viewModelScope.launch {
            try {
                subjectRepo.observeById(subjectId).collectLatest { subj ->
                    if (subj == null) {
                        _state.update { it.copy(isLoading = false, errorMessage = "Subject not found") }
                        return@collectLatest
                    }
                    _state.update { it.copy(isLoading = false, subject = subj) }
                }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "SubjectDetailViewModel.subject id=$subjectId")
            }
        }
        // Why combine(): recompute the attendance summary reactively whenever the subject's
        // attendance records OR slots change, so marking attendance elsewhere and returning
        // here shows fresh %/max (previously computed once in init → stale on resume).
        viewModelScope.launch {
            try {
                combine(
                    attendanceRepo.observeBySubject(subjectId),
                    slotRepo.observeBySubject(subjectId)
                ) { _, _ -> }.collectLatest {
                    val summary = runCatching { calcAttendance(subjectId) }.getOrNull()
                    _state.update { it.copy(attendanceSummary = summary) }
                }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "SubjectDetailViewModel.attendance")
            }
        }
        viewModelScope.launch {
            try {
                slotRepo.observeBySubject(subjectId).collectLatest { slots ->
                    _state.update { it.copy(slots = slots) }
                }
            } catch (_: Throwable) {}
        }
        viewModelScope.launch {
            try {
                postingRepo.observeBySubject(subjectId).collectLatest { postings ->
                    _state.update { it.copy(postings = postings) }
                    val progressList = runCatching { calcPostingProgress(subjectId) }.getOrDefault(emptyList())
                    val progressMap = progressList.associateBy { it.postingId }
                    _state.update { it.copy(postingProgress = progressMap) }
                }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "SubjectDetailViewModel.postings")
            }
        }
        viewModelScope.launch {
            calcStudyMinutes(subjectId).collectLatest { m ->
                _state.update { it.copy(studyMinutesTotal = m) }
            }
        }
        viewModelScope.launch {
            try {
                logbookRepo.observeCountBySubject(subjectId).collectLatest { c ->
                    _state.update { it.copy(logbookCount = c) }
                }
            } catch (_: Throwable) {}
        }
        viewModelScope.launch {
            try {
                geofenceRepo.observeBySubject(subjectId).collectLatest { list ->
                    _state.update { it.copy(geofenceConfigured = list.isNotEmpty()) }
                }
            } catch (_: Throwable) {}
        }
        viewModelScope.launch {
            try {
                qrRepo.observeBySubject(subjectId).collectLatest { code ->
                    _state.update { it.copy(qrConfigured = code != null) }
                }
            } catch (_: Throwable) {}
        }
    }

    fun onEdit() = _events.trySend(SubjectDetailEvent.NavigateToEdit(subjectId))
    fun onManageSlots() = _events.trySend(SubjectDetailEvent.NavigateToManageSlots(subjectId))
    fun onManagePostings() = _events.trySend(SubjectDetailEvent.NavigateToManagePostings(subjectId))
    fun onManageGeofences() = _events.trySend(SubjectDetailEvent.NavigateToManageGeofences(subjectId))
    fun onManageQr() = _events.trySend(SubjectDetailEvent.NavigateToManageQr(subjectId))
    fun onLogbook() = _events.trySend(SubjectDetailEvent.NavigateToLogbook(subjectId))
    fun onStartStudySession() = _events.trySend(SubjectDetailEvent.NavigateToStartStudySession(subjectId))
    fun onMarkAttendance() = _events.trySend(SubjectDetailEvent.NavigateToMarkAttendance(subjectId))
    fun onViewAttendance() = _events.trySend(SubjectDetailEvent.NavigateToAttendanceDetail(subjectId))

    fun onDeleteClick() = _state.update { it.copy(showDeleteConfirm = true) }
    fun onDeleteDismiss() = _state.update { it.copy(showDeleteConfirm = false) }
    fun onDeleteConfirm() {
        viewModelScope.launch {
            val ok = runCatching { deleteSubject(subjectId) is DeleteSubjectUseCase.Result.Success }.getOrDefault(false)
            if (ok) {
                _events.trySend(SubjectDetailEvent.ShowMessage("Subject deleted"))
                _events.trySend(SubjectDetailEvent.NavigateBack)
            } else {
                _state.update { it.copy(showDeleteConfirm = false) }
                _events.trySend(SubjectDetailEvent.ShowMessage("Delete failed"))
            }
        }
    }
}
