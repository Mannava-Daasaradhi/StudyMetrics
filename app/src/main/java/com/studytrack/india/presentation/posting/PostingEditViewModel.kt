package com.studytrack.india.presentation.posting

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.model.ClinicalPosting
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.posting.CreatePostingUseCase
import com.studytrack.india.domain.usecase.posting.GetPostingByIdUseCase
import com.studytrack.india.domain.usecase.posting.PostingSaveResult
import com.studytrack.india.domain.usecase.posting.UpdatePostingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class PostingEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val subjectRepo: SubjectRepository,
    private val periodRepo: AcademicPeriodRepository,
    private val getPostingById: GetPostingByIdUseCase,
    private val createPosting: CreatePostingUseCase,
    private val updatePosting: UpdatePostingUseCase
) : ViewModel() {

    private val subjectIdArg: Long = savedStateHandle.get<Long>(ARG_SUBJECT_ID) ?: -1L
    private val postingIdArg: Long = savedStateHandle.get<Long>(ARG_POSTING_ID) ?: NEW_POSTING_SENTINEL
    private val isEditingFlag: Boolean = postingIdArg != NEW_POSTING_SENTINEL

    private val _uiState = MutableStateFlow(PostingEditUiState(isLoading = true, isEditing = isEditingFlag))
    val uiState: StateFlow<PostingEditUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<PostingEditEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<PostingEditEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            val subject = subjectRepo.getById(subjectIdArg)
            if (subject == null) {
                _events.tryEmit(PostingEditEvent.SubjectNotFound)
                return@launch
            }
            val period = periodRepo.getById(subject.academicPeriodId)
            if (period == null || period.profileType != StudentProfile.MEDICAL) {
                _events.tryEmit(PostingEditEvent.NotMedical)
                return@launch
            }
            if (isEditingFlag) {
                val existing = getPostingById.once(postingIdArg)
                if (existing == null) {
                    _events.tryEmit(PostingEditEvent.NotFound)
                    return@launch
                }
                _uiState.value = PostingEditUiState(
                    isLoading = false,
                    isEditing = true,
                    subjectId = subject.id,
                    subjectName = subject.name,
                    department = existing.department,
                    postingStartDate = existing.postingStartDate,
                    postingEndDate = existing.postingEndDate,
                    minHoursText = existing.minHours.toString()
                )
            } else {
                _uiState.value = PostingEditUiState(
                    isLoading = false,
                    isEditing = false,
                    subjectId = subject.id,
                    subjectName = subject.name,
                    department = subject.department.orEmpty(),
                    minHoursText = subject.minPostingHours?.toString().orEmpty()
                )
            }
        }
    }

    fun onDepartmentChange(value: String) {
        _uiState.update { it.copy(department = value.take(ClinicalPosting.MAX_DEPARTMENT_LENGTH), deptError = null) }
    }

    fun onStartDateChange(date: LocalDate) {
        _uiState.update { it.copy(postingStartDate = date, dateError = null) }
    }

    fun onEndDateChange(date: LocalDate) {
        _uiState.update { it.copy(postingEndDate = date, dateError = null) }
    }

    fun onMinHoursChange(value: String) {
        _uiState.update { it.copy(minHoursText = value.filter { c -> c.isDigit() }.take(4), hoursError = null) }
    }

    fun onSave() {
        val state = _uiState.value
        val start = state.postingStartDate
        val end = state.postingEndDate
        if (start == null || end == null) {
            _uiState.update { it.copy(dateError = "Pick both dates") }
            return
        }
        val hours = state.minHoursText.toIntOrNull()
        if (hours == null) {
            _uiState.update { it.copy(hoursError = "Enter posting hours") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, generalError = null) }
            val result: PostingSaveResult = if (state.isEditing) {
                updatePosting(postingIdArg, state.department, start, end, hours)
            } else {
                createPosting(state.subjectId, state.department, start, end, hours)
            }
            applyResult(result)
        }
    }

    private fun applyResult(result: PostingSaveResult) {
        when (result) {
            is PostingSaveResult.Success -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(PostingEditEvent.Saved)
            }
            PostingSaveResult.BlankDepartment ->
                _uiState.update { it.copy(isSubmitting = false, deptError = "Enter a department") }
            PostingSaveResult.InvalidDateRange ->
                _uiState.update { it.copy(isSubmitting = false, dateError = "Start date must be on or before end date") }
            PostingSaveResult.InvalidHours ->
                _uiState.update { it.copy(isSubmitting = false, hoursError = "Hours must be 1-500") }
            PostingSaveResult.SubjectNotFound -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(PostingEditEvent.SubjectNotFound)
            }
            PostingSaveResult.NotMedical -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(PostingEditEvent.NotMedical)
            }
            PostingSaveResult.PeriodNotFound -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(PostingEditEvent.SubjectNotFound)
            }
            PostingSaveResult.NotFound -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(PostingEditEvent.NotFound)
            }
            is PostingSaveResult.Error ->
                _uiState.update { it.copy(isSubmitting = false, generalError = result.message) }
        }
    }

    companion object {
        const val ARG_SUBJECT_ID: String = "subjectId"
        const val ARG_POSTING_ID: String = "postingId"
        const val NEW_POSTING_SENTINEL: Long = -1L
    }
}
