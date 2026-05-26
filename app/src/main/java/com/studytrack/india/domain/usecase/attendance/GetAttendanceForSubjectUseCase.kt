package com.studytrack.india.domain.usecase.attendance

import com.studytrack.india.domain.model.AttendanceRecord
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetAttendanceForSubjectUseCase @Inject constructor(
    private val repo: AttendanceRecordRepository
) {
    operator fun invoke(subjectId: Long): Flow<List<AttendanceRecord>> = repo.observeBySubject(subjectId)
    fun inRange(subjectId: Long, start: LocalDate, end: LocalDate): Flow<List<AttendanceRecord>> =
        repo.observeBySubjectInRange(subjectId, start, end)
}
