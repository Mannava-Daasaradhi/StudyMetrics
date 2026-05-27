package com.studytrack.india.domain.usecase.notification

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.notification.NotificationHelper
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.ClinicalPostingRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.attendance.CalculatePostingProgressUseCase
import com.studytrack.india.domain.usecase.holiday.IsHolidayUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import kotlinx.coroutines.flow.first
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class HandleClinicalPostingFireUseCase @Inject constructor(
    private val postingRepo: ClinicalPostingRepository,
    private val subjectRepo: SubjectRepository,
    private val getActiveSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val calcProgress: CalculatePostingProgressUseCase,
    private val isHoliday: IsHolidayUseCase,
    private val appSettings: AppSettingsRepository,
    private val notifications: NotificationHelper,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(): NotificationDispatchResult {
        return try {
            val settings = appSettings.observe().first() ?: return NotificationDispatchResult.NotMedical
            if (settings.studentProfile != StudentProfile.MEDICAL) {
                return NotificationDispatchResult.NotMedical
            }
            if (!settings.clinicalPostingReminderEnabled) {
                return NotificationDispatchResult.Suppressed
            }
            val today = clock.today()
            if (isHoliday(today)) return NotificationDispatchResult.SuppressedHoliday

            val subjects = getActiveSubjects().first()
            data class PostingShort(
                val posting: com.studytrack.india.domain.model.ClinicalPosting,
                val subject: com.studytrack.india.domain.model.Subject,
                val hoursShort: Int
            )
            val activeWithShort = mutableListOf<PostingShort>()
            for (subject in subjects) {
                val postings = postingRepo.observeBySubject(subject.id).first()
                    .filter { it.containsDate(today) }
                if (postings.isEmpty()) continue
                val progresses = calcProgress(subject.id)
                for (posting in postings) {
                    val prog = progresses.find { it.postingId == posting.id }
                    if (prog != null && prog.hoursShort > 0) {
                        activeWithShort.add(PostingShort(posting, subject, prog.hoursShort))
                    }
                }
            }

            if (activeWithShort.isEmpty()) return NotificationDispatchResult.SuppressedNoMatch

            val worst = activeWithShort.maxByOrNull { it.hoursShort }!!
            val daysIn = ChronoUnit.DAYS.between(worst.posting.postingStartDate, today)
                .toInt().coerceAtLeast(1)
            val totalDays = ChronoUnit.DAYS.between(
                worst.posting.postingStartDate, worst.posting.postingEndDate
            ).toInt().coerceAtLeast(daysIn)

            notifications.showClinicalPostingReminder(
                posting = worst.posting,
                subject = worst.subject,
                hoursShort = worst.hoursShort,
                dayInPosting = daysIn,
                totalDays = totalDays
            )
            NotificationDispatchResult.Prompted
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "HandleClinicalPostingFireUseCase")
            NotificationDispatchResult.Error(t.message ?: "Unknown")
        }
    }
}
