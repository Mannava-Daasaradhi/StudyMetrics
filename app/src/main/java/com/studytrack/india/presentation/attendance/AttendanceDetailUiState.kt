package com.studytrack.india.presentation.attendance

import com.studytrack.india.domain.model.AttendanceRecord
import com.studytrack.india.domain.model.AttendanceSummary
import com.studytrack.india.domain.model.Subject

data class AttendanceDetailUiState(
    val isLoading: Boolean = true,
    val subject: Subject? = null,
    val summary: AttendanceSummary? = null,
    val records: List<AttendanceRecord> = emptyList(),
    val errorMessage: String? = null,
    val notFound: Boolean = false
)
