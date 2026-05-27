package com.studytrack.india.core.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.studytrack.india.R
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.NotificationChannelIds
import com.studytrack.india.core.util.NotificationConstants
import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.model.ClinicalPosting
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.MainActivity
import com.studytrack.india.presentation.navigation.Destinations
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Centralised notification builder + channel registrar. Owns 5
 * channels (Module 11's ATTENDANCE_PROMPT + Module 14's 4); Module
 * 13's STUDY_SESSION_TIMER is owned by StudySessionNotificationHelper.
 *
 * Eager init via constructor — channels exist before the first
 * worker fires, even on first launch.
 */
@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
    private val crashReporter: CrashReporter
) {

    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM")

    init {
        try { ensureAllChannels() } catch (t: Throwable) {
            crashReporter.recordCrash(t, "NotificationHelper.init")
        }
    }

    fun ensureAllChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        nm.createNotificationChannel(
            NotificationChannel(
                NotificationChannelIds.ATTENDANCE_PROMPT,
                "Attendance prompts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders to mark attendance shortly after a class ends."
                setShowBadge(true)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(
                NotificationChannelIds.CLASS_REMINDER,
                "Class reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "15-minute heads-up before each scheduled class."
                enableLights(true)
                enableVibration(true)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(
                NotificationChannelIds.DAILY_ATTENDANCE_ALERT,
                "Daily attendance summary",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "08:00 morning summary of subjects below your threshold."
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(
                NotificationChannelIds.CLINICAL_POSTING,
                "Clinical posting hours",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "07:30 daily reminder when an active posting is short on hours."
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(
                NotificationChannelIds.IA_COUNTDOWN,
                "Internal assessment countdown",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "3-day-out reminder for each IA date."
                enableLights(true)
                enableVibration(true)
            }
        )
    }

    // -------- Module 11 — attendance prompt (kept identical) --------

    fun showAttendancePrompt(slot: ClassSlot, subject: Subject, date: LocalDate) {
        if (!hasPostPermission()) return
        val notifId = notifIdForSlot(NotificationConstants.PROMPT_PI_REQUEST_BASE, slot.id, date)
        val deepLinkRoute = Destinations.QuickMark.route(slot.id, date)
        val pi = buildOpenAppPendingIntent(notifId, deepLinkRoute)
        val endTimeFmt = slot.endTime.format(timeFormatter)
        val body = "Slot ended at $endTimeFmt. Tap to mark."
        val builder = NotificationCompat.Builder(context, NotificationChannelIds.ATTENDANCE_PROMPT)
            .setSmallIcon(R.drawable.ic_attendance_prompt)
            .setContentTitle("Did you attend ${subject.name}?")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
        post(notifId, builder, "showAttendancePrompt")
    }

    fun cancelAttendancePrompt(slotId: Long, date: LocalDate) {
        try {
            val id = notifIdForSlot(NotificationConstants.PROMPT_PI_REQUEST_BASE, slotId, date)
            NotificationManagerCompat.from(context).cancel(id)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "NotificationHelper.cancelAttendancePrompt")
        }
    }

    // -------- Module 14 — class reminder --------

    fun showClassReminder(slot: ClassSlot, subject: Subject, date: LocalDate) {
        if (!hasPostPermission()) return
        val notifId = notifIdForSlot(NotificationConstants.CLASS_REMINDER_PI_BASE, slot.id, date)
        val deepLinkRoute = Destinations.AttendanceDetail.build(subject.id)
        val pi = buildOpenAppPendingIntent(notifId, deepLinkRoute)
        val room = slot.roomNumber?.let { " in $it" } ?: ""
        val body = "${subject.name} at ${slot.startTime.format(timeFormatter)}$room"
        val builder = NotificationCompat.Builder(context, NotificationChannelIds.CLASS_REMINDER)
            .setSmallIcon(R.drawable.ic_class_reminder)
            .setContentTitle("Class in 15 min")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
        post(notifId, builder, "showClassReminder")
    }

    // -------- Module 14 — daily attendance alert --------

    fun showDailyAttendanceAlert(atRiskCount: Int, topThree: List<String>) {
        if (!hasPostPermission()) return
        if (atRiskCount <= 0) return
        val notifId = NotificationConstants.DAILY_ALERT_PI_BASE
        val pi = buildOpenAppPendingIntent(notifId, Destinations.AttendanceSummary.route)
        val title = "$atRiskCount subject${if (atRiskCount == 1) "" else "s"} below threshold"
        val body = topThree.joinToString(", ")
        val builder = NotificationCompat.Builder(context, NotificationChannelIds.DAILY_ATTENDANCE_ALERT)
            .setSmallIcon(R.drawable.ic_daily_alert)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
        post(notifId, builder, "showDailyAttendanceAlert")
    }

    // -------- Module 14 — clinical posting --------

    fun showClinicalPostingReminder(
        posting: ClinicalPosting,
        subject: Subject,
        hoursShort: Int,
        dayInPosting: Int,
        totalDays: Int
    ) {
        if (!hasPostPermission()) return
        val notifId = NotificationConstants.CLINICAL_POSTING_PI_BASE +
                posting.id.toInt().and(0xFF)
        val pi = buildOpenAppPendingIntent(notifId, Destinations.AttendanceDetail.build(subject.id))
        val title = "${posting.department}: ${hoursShort}h short"
        val body = "Today is day $dayInPosting of $totalDays."
        val builder = NotificationCompat.Builder(context, NotificationChannelIds.CLINICAL_POSTING)
            .setSmallIcon(R.drawable.ic_clinical_posting)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
        post(notifId, builder, "showClinicalPostingReminder")
    }

    // -------- Module 14 — IA countdown --------

    fun showIaCountdown(subject: Subject, iaDate: LocalDate, daysAway: Int) {
        if (!hasPostPermission()) return
        val notifId = NotificationConstants.IA_COUNTDOWN_PI_BASE +
                ((subject.id.toInt() xor iaDate.toEpochDay().toInt()) and 0xFFFF)
        val pi = buildOpenAppPendingIntent(notifId, Destinations.AttendanceDetail.build(subject.id))
        val title = "${subject.name} IA in $daysAway day${if (daysAway == 1) "" else "s"}"
        val body = "Scheduled ${iaDate.format(dateFormatter)}. Tap to review."
        val builder = NotificationCompat.Builder(context, NotificationChannelIds.IA_COUNTDOWN)
            .setSmallIcon(R.drawable.ic_ia_countdown)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
        post(notifId, builder, "showIaCountdown")
    }

    // -------- Shared helpers --------

    private fun buildOpenAppPendingIntent(notifId: Int, deepLinkRoute: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            putExtra(NotificationConstants.EXTRA_DEEP_LINK_ROUTE, deepLinkRoute)
            putExtra(NotificationConstants.EXTRA_NOTIFICATION_ID, notifId)
            data = android.net.Uri.parse("studytrack://notif/$notifId")
        }
        return PendingIntent.getActivity(
            context, notifId, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun notifIdForSlot(base: Int, slotId: Long, date: LocalDate): Int {
        val raw = base + (slotId.toInt() xor date.toEpochDay().toInt())
        return raw and 0x7FFFFFFF
    }

    @SuppressLint("MissingPermission") // permission guarded by hasPostPermission() at all call sites
    private fun post(id: Int, builder: NotificationCompat.Builder, ctx: String) {
        try {
            NotificationManagerCompat.from(context).notify(id, builder.build())
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "NotificationHelper.$ctx")
        }
    }

    private fun hasPostPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else true
}
