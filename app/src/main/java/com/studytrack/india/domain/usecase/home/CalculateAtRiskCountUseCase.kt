package com.studytrack.india.domain.usecase.home

import com.studytrack.india.core.model.AttendanceCategoryStatus
import com.studytrack.india.domain.usecase.attendance.CalculateSubjectAttendanceUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class CalculateAtRiskCountUseCase @Inject constructor(
    private val getActiveSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val calc: CalculateSubjectAttendanceUseCase
) {
    operator fun invoke(): Flow<Int> = flow {
        val subjects = getActiveSubjects().first()
        var count = 0
        subjects.forEach { subj ->
            // Why: CalculateSubjectAttendanceUseCase is suspend, not Flow.
            val summary = calc(subj.id)
            if (summary?.status == AttendanceCategoryStatus.AT_RISK ||
                summary?.status == AttendanceCategoryStatus.DETAINED
            ) count++
        }
        emit(count)
    }
}
