package com.studytrack.india.domain.usecase.attendance

import com.studytrack.india.core.model.AttendanceCategoryStatus
import com.studytrack.india.core.model.MedicalClassType
import com.studytrack.india.domain.model.AttendanceSummary
import com.studytrack.india.domain.model.PillarSummary
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject

// Aggregates held/attended/scheduled per pillar — NEVER averages per-subject percentages (rule #5).
class CalculatePillarAttendanceUseCase @Inject constructor(
    private val getSubjectsForActivePeriod: GetAllSubjectsForActivePeriodUseCase,
    private val calculateSubjectAttendance: CalculateSubjectAttendanceUseCase,
    private val settingsRepo: AppSettingsRepository
) {
    suspend operator fun invoke(asOfDate: LocalDate? = null): List<PillarSummary> {
        val subjects = getSubjectsForActivePeriod().first()
        val settings = settingsRepo.getOnce() ?: return emptyList()
        val threshold = settings.attendanceThreshold

        data class Bucket(var held: Int = 0, var attended: Int = 0, var scheduled: Int = 0, var count: Int = 0)
        val buckets = mapOf(
            PillarSummary.Pillar.THEORY to Bucket(),
            PillarSummary.Pillar.PRACTICAL to Bucket(),
            PillarSummary.Pillar.CLINICAL to Bucket()
        )

        subjects.forEach { subject ->
            val pillar = pillarOf(subject.classType) ?: return@forEach
            val summary: AttendanceSummary = calculateSubjectAttendance(subject.id, asOfDate) ?: return@forEach
            val b = buckets[pillar]!!
            b.held += summary.totalHeld
            b.attended += summary.totalAttended
            b.scheduled += summary.totalScheduled
            b.count++
        }

        return PillarSummary.Pillar.values().map { pillar ->
            val b = buckets[pillar]!!
            val currentPercent: Float =
                if (b.held > 0) b.attended.toFloat() / b.held.toFloat() * 100f else 0f
            val remaining = (b.scheduled - b.held).coerceAtLeast(0)
            val maxAchievablePercent: Float =
                if (b.scheduled > 0) (b.attended + remaining).toFloat() / b.scheduled.toFloat() * 100f else 100f
            val status: AttendanceCategoryStatus = when {
                b.scheduled > 0 && maxAchievablePercent < threshold -> AttendanceCategoryStatus.DETAINED
                b.held > 0 && currentPercent < threshold -> AttendanceCategoryStatus.AT_RISK
                else -> AttendanceCategoryStatus.OK
            }
            PillarSummary(
                pillar = pillar,
                totalHeld = b.held,
                totalAttended = b.attended,
                totalScheduled = b.scheduled,
                currentPercent = currentPercent,
                maxAchievablePercent = maxAchievablePercent,
                status = status,
                thresholdPercent = threshold,
                subjectCount = b.count
            )
        }
    }

    private fun pillarOf(classType: MedicalClassType?): PillarSummary.Pillar? = when (classType) {
        MedicalClassType.THEORY, MedicalClassType.TUTORIAL -> PillarSummary.Pillar.THEORY
        MedicalClassType.PRACTICAL -> PillarSummary.Pillar.PRACTICAL
        MedicalClassType.CLINICAL_POSTING, MedicalClassType.WARD_ROUND -> PillarSummary.Pillar.CLINICAL
        null -> null
    }
}
