package com.studytrack.india.domain.usecase.attendance

import com.studytrack.india.domain.model.PostingProgress
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import com.studytrack.india.domain.repository.ClinicalPostingRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class CalculatePostingProgressUseCase @Inject constructor(
    private val postingRepo: ClinicalPostingRepository,
    private val attendanceRepo: AttendanceRecordRepository
) {
    suspend operator fun invoke(subjectId: Long): List<PostingProgress> {
        val postings = postingRepo.observeBySubject(subjectId).first()
        if (postings.isEmpty()) return emptyList()
        val records = attendanceRepo.observeBySubject(subjectId).first()
        return postings.map { posting ->
            val hoursDone = records
                .filter { it.postingId == posting.id }
                .sumOf { it.hoursAttended ?: 0 }
            PostingProgress(
                postingId = posting.id,
                department = posting.department,
                minHours = posting.minHours,
                hoursDone = hoursDone,
                hoursShort = (posting.minHours - hoursDone).coerceAtLeast(0)
            )
        }
    }
}
