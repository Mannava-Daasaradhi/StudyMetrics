package com.studytrack.india.domain.usecase.attendance

import com.studytrack.india.domain.model.AttendanceRecord
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import java.time.LocalDate
import javax.inject.Inject

class GetExistingAttendanceUseCase @Inject constructor(
    private val repo: AttendanceRecordRepository
) {
    suspend operator fun invoke(
        subjectId: Long, date: LocalDate, slotId: Long?, postingId: Long?
    ): AttendanceRecord? = repo.findExisting(subjectId, date, slotId, postingId)
}
