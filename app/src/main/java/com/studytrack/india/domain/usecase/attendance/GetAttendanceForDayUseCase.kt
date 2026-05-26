package com.studytrack.india.domain.usecase.attendance

import com.studytrack.india.domain.model.AttendanceRecord
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetAttendanceForDayUseCase @Inject constructor(
    private val repo: AttendanceRecordRepository
) {
    operator fun invoke(date: LocalDate): Flow<List<AttendanceRecord>> = repo.observeByDay(date)
}
