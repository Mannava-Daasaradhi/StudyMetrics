package com.studytrack.india.presentation.subject

import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.model.AttendanceSummary
import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.model.ClinicalPosting
import com.studytrack.india.domain.model.PostingProgress
import com.studytrack.india.domain.model.Subject

data class SubjectDetailUiState(
    val isLoading: Boolean = true,
    val studentProfile: StudentProfile = StudentProfile.ENGINEERING,
    val subject: Subject? = null,
    val attendanceSummary: AttendanceSummary? = null,
    val slots: List<ClassSlot> = emptyList(),
    val postings: List<ClinicalPosting> = emptyList(),
    val postingProgress: Map<Long, PostingProgress> = emptyMap(),
    val studyMinutesTotal: Int = 0,
    val logbookCount: Int = 0,
    val geofenceConfigured: Boolean = false,
    val qrConfigured: Boolean = false,
    val showDeleteConfirm: Boolean = false,
    val errorMessage: String? = null
)

sealed interface SubjectDetailEvent {
    data class NavigateToEdit(val subjectId: Long) : SubjectDetailEvent
    data class NavigateToManageSlots(val subjectId: Long) : SubjectDetailEvent
    data class NavigateToManagePostings(val subjectId: Long) : SubjectDetailEvent
    data class NavigateToManageGeofences(val subjectId: Long) : SubjectDetailEvent
    data class NavigateToManageQr(val subjectId: Long) : SubjectDetailEvent
    data class NavigateToLogbook(val subjectId: Long) : SubjectDetailEvent
    data class NavigateToStartStudySession(val subjectId: Long) : SubjectDetailEvent
    data class NavigateToMarkAttendance(val subjectId: Long) : SubjectDetailEvent
    data class NavigateToAttendanceDetail(val subjectId: Long) : SubjectDetailEvent
    data object NavigateBack : SubjectDetailEvent
    data class ShowMessage(val text: String) : SubjectDetailEvent
}
