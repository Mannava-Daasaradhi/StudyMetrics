package com.studytrack.india.presentation.subject

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.model.MedicalClassType
import com.studytrack.india.core.model.SubjectType
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.usecase.period.GetActivePeriodUseCase
import com.studytrack.india.domain.usecase.subject.CreateSubjectUseCase
import com.studytrack.india.domain.usecase.subject.GetSubjectByIdUseCase
import com.studytrack.india.domain.usecase.subject.SubjectSaveResult
import com.studytrack.india.domain.usecase.subject.UpdateSubjectUseCase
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
class SubjectEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getActivePeriod: GetActivePeriodUseCase,
    private val getSubjectById: GetSubjectByIdUseCase,
    private val createSubject: CreateSubjectUseCase,
    private val updateSubject: UpdateSubjectUseCase
) : ViewModel() {

    companion object {
        const val ARG_SUBJECT_ID = "subjectId"
        const val NEW_SUBJECT_SENTINEL = -1L

        // Convert a "%-only" college figure into an attended count given total held.
        private fun attendedFromPercent(held: Int, percent: Float): Int =
            Math.round(percent.coerceIn(0f, 100f) / 100f * held).coerceIn(0, held)
    }

    private val subjectId: Long = savedStateHandle[ARG_SUBJECT_ID] ?: NEW_SUBJECT_SENTINEL
    private val isNewSubject: Boolean = subjectId == NEW_SUBJECT_SENTINEL

    private val _uiState = MutableStateFlow(SubjectEditUiState())
    val uiState: StateFlow<SubjectEditUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SubjectEditEvent>()
    val events: SharedFlow<SubjectEditEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            if (isNewSubject) {
                val period = getActivePeriod().first()
                if (period == null) {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(SubjectEditEvent.NoActivePeriod)
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            academicPeriodId = period.id,
                            profileType = period.profileType
                        )
                    }
                }
            } else {
                val subject = getSubjectById.once(subjectId)
                if (subject == null) {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(SubjectEditEvent.NotFound)
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            academicPeriodId = subject.academicPeriodId,
                            profileType = if (subject.isMedical) com.studytrack.india.core.model.StudentProfile.MEDICAL
                                          else com.studytrack.india.core.model.StudentProfile.ENGINEERING,
                            name = subject.name,
                            code = subject.code,
                            subjectType = subject.subjectType,
                            classType = subject.classType,
                            credits = subject.credits,
                            subjectColor = subject.subjectColor,
                            teacherName = subject.teacherName ?: "",
                            department = subject.department ?: "",
                            minPostingHoursText = subject.minPostingHours?.toString() ?: "",
                            internalAssessmentDate1 = subject.internalAssessmentDate1,
                            internalAssessmentDate2 = subject.internalAssessmentDate2,
                            priorHeldText = if (subject.priorHeld > 0) subject.priorHeld.toString() else "",
                            priorAttendedText = if (subject.priorHeld > 0) subject.priorAttended.toString() else ""
                        )
                    }
                }
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value.take(Subject.MAX_NAME_LENGTH), nameError = null) }
    }

    fun onCodeChange(value: String) {
        _uiState.update { it.copy(code = value.take(Subject.MAX_CODE_LENGTH), codeError = null) }
    }

    fun onSubjectTypeChange(type: SubjectType) {
        _uiState.update { it.copy(subjectType = type) }
    }

    fun onClassTypeChange(type: MedicalClassType) {
        _uiState.update { it.copy(classType = type, departmentError = null, minPostingHoursError = null) }
    }

    fun onCreditsChange(credits: Int) {
        _uiState.update { it.copy(credits = credits) }
    }

    fun onColorChange(color: Int) {
        _uiState.update { it.copy(subjectColor = color) }
    }

    fun onTeacherNameChange(value: String) {
        _uiState.update { it.copy(teacherName = value.take(Subject.MAX_TEACHER_LENGTH)) }
    }

    fun onDepartmentChange(value: String) {
        _uiState.update { it.copy(department = value.take(Subject.MAX_DEPARTMENT_LENGTH), departmentError = null) }
    }

    fun onMinPostingHoursChange(value: String) {
        val filtered = value.filter { it.isDigit() }.take(4)
        _uiState.update { it.copy(minPostingHoursText = filtered, minPostingHoursError = null) }
    }

    fun onPriorHeldChange(value: String) {
        val filtered = value.filter { it.isDigit() }.take(5)
        _uiState.update { st ->
            val held = filtered.toIntOrNull()
            val pct = st.priorPercentText.toFloatOrNull()
            // Re-derive attended if the user is in "% mode" (a % was typed).
            val attended = if (pct != null && held != null) {
                attendedFromPercent(held, pct).toString()
            } else st.priorAttendedText
            st.copy(priorHeldText = filtered, priorAttendedText = attended)
        }
    }

    fun onPriorAttendedChange(value: String) {
        val filtered = value.filter { it.isDigit() }.take(5)
        // Typing a count directly is a manual override — drop the % aid.
        _uiState.update { it.copy(priorAttendedText = filtered, priorPercentText = "") }
    }

    fun onPriorPercentChange(value: String) {
        // Digits + a single decimal point, capped at 100.
        val cleaned = value.filter { it.isDigit() || it == '.' }
        val singleDot = cleaned.indexOf('.').let { i ->
            if (i < 0) cleaned else cleaned.substring(0, i + 1) + cleaned.substring(i + 1).replace(".", "")
        }.take(5)
        _uiState.update { st ->
            val held = st.priorHeldText.toIntOrNull()
            val pct = singleDot.toFloatOrNull()
            val attended = if (pct != null && held != null) {
                attendedFromPercent(held, pct).toString()
            } else st.priorAttendedText
            st.copy(priorPercentText = singleDot, priorAttendedText = attended)
        }
    }

    fun onIaDate1Change(date: LocalDate) {
        _uiState.update { it.copy(internalAssessmentDate1 = date) }
    }

    fun onIaDate2Change(date: LocalDate) {
        _uiState.update { it.copy(internalAssessmentDate2 = date) }
    }

    fun onSave() {
        val state = _uiState.value
        if (!state.canSave) return
        _uiState.update { it.copy(isSaving = true, generalError = null) }

        viewModelScope.launch {
            val minPostingHours = state.minPostingHoursText.toIntOrNull()
            val priorHeld = state.priorHeldValue ?: 0
            // A held count with no attended count means 0 attended; clamp to held.
            val priorAttended = (state.priorAttendedValue ?: 0).coerceIn(0, priorHeld)

            val result = if (isNewSubject) {
                createSubject(
                    academicPeriodId = state.academicPeriodId,
                    name = state.name,
                    code = state.code,
                    subjectType = state.subjectType,
                    classType = state.classType,
                    credits = state.credits,
                    subjectColor = state.subjectColor,
                    teacherName = state.teacherName.ifBlank { null },
                    department = if (state.isClinicalPosting) state.department.ifBlank { null } else null,
                    minPostingHours = if (state.isClinicalPosting) minPostingHours else null,
                    internalAssessmentDate1 = state.internalAssessmentDate1,
                    internalAssessmentDate2 = state.internalAssessmentDate2,
                    priorHeld = priorHeld,
                    priorAttended = priorAttended
                )
            } else {
                updateSubject(
                    subjectId = subjectId,
                    name = state.name,
                    code = state.code,
                    subjectType = state.subjectType,
                    classType = state.classType,
                    credits = state.credits,
                    subjectColor = state.subjectColor,
                    teacherName = state.teacherName.ifBlank { null },
                    department = if (state.isClinicalPosting) state.department.ifBlank { null } else null,
                    minPostingHours = if (state.isClinicalPosting) minPostingHours else null,
                    internalAssessmentDate1 = state.internalAssessmentDate1,
                    internalAssessmentDate2 = state.internalAssessmentDate2,
                    priorHeld = priorHeld,
                    priorAttended = priorAttended
                )
            }

            when (result) {
                is SubjectSaveResult.Success -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _events.emit(SubjectEditEvent.Saved)
                }
                SubjectSaveResult.BlankName ->
                    _uiState.update { it.copy(isSaving = false, nameError = "Name cannot be blank") }
                SubjectSaveResult.BlankCode ->
                    _uiState.update { it.copy(isSaving = false, codeError = "Code cannot be blank") }
                SubjectSaveResult.InvalidCredits ->
                    _uiState.update { it.copy(isSaving = false, generalError = "Credits must be 1–10") }
                SubjectSaveResult.DuplicateCode ->
                    _uiState.update { it.copy(isSaving = false, codeError = "This code already exists in the period") }
                SubjectSaveResult.InvalidPostingHours ->
                    _uiState.update { it.copy(isSaving = false, minPostingHoursError = "Hours must be 0–500") }
                SubjectSaveResult.InvalidBaseline ->
                    _uiState.update { it.copy(isSaving = false, generalError = "Starting attendance: attended can't exceed classes held") }
                SubjectSaveResult.PeriodNotFound ->
                    _uiState.update { it.copy(isSaving = false, generalError = "Active period not found") }
                SubjectSaveResult.NoSettings ->
                    _uiState.update { it.copy(isSaving = false, generalError = "Settings not loaded") }
                SubjectSaveResult.ProfileMismatch ->
                    _uiState.update { it.copy(isSaving = false, generalError = "Profile mismatch with period") }
                SubjectSaveResult.MissingSubjectType ->
                    _uiState.update { it.copy(isSaving = false, generalError = "Select a subject type") }
                SubjectSaveResult.UnexpectedSubjectType ->
                    _uiState.update { it.copy(isSaving = false, generalError = "Medical subjects use class type, not subject type") }
                SubjectSaveResult.MissingClassType ->
                    _uiState.update { it.copy(isSaving = false, generalError = "Select a class type") }
                SubjectSaveResult.UnexpectedClassType ->
                    _uiState.update { it.copy(isSaving = false, generalError = "Engineering subjects use subject type, not class type") }
                SubjectSaveResult.NotFound ->
                    _uiState.update { it.copy(isSaving = false, generalError = "Subject not found") }
                is SubjectSaveResult.Error ->
                    _uiState.update { it.copy(isSaving = false, generalError = result.message) }
            }
        }
    }
}
