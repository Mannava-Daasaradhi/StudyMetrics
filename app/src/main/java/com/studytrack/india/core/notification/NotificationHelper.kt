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
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.MainActivity
import com.studytrack.india.presentation.navigation.Destinations
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Centralised builder for system-tray notifications. Module 11 ships only
 * the ATTENDANCE_PROMPT channel; Module 14 will add more by extending
 * [ensureAllChannels].
 *
 * Why a Singleton: channels live for the lifetime of the app's notification-
 * manager registration. Centralising the creation in one place avoids
 * "channel created twice with diverging IMPORTANCE" drift between modules.
 */
@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
    private val crashReporter: CrashReporter
) {

    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    init {
        try {
            ensureAllChannels()
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "NotificationHelper.init.ensureAllChannels")
        }
    }

    /**
     * Idempotent — create all channels owned by this module. Safe to call
     * multiple times. Channels persist user-set Sound/Vibration/Importance
     * across calls (system enforces this; we don't override).
     */
    fun ensureAllChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val attendance = NotificationChannel(
            NotificationChannelIds.ATTENDANCE_PROMPT,
            "Attendance prompts",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminders to mark attendance shortly after a class ends. " +
                          "Fires only when no record was already captured by GPS or QR."
            setShowBadge(true)
            enableLights(true)
            enableVibration(true)
        }
        nm.createNotificationChannel(attendance)
    }

    /**
     * Surface an attendance-prompt notification. No-op if POST_NOTIFICATIONS
     * is not granted on API 33+.
     */
    @SuppressLint("MissingPermission") // Permission checked by hasPostPermission() above the call.
    fun showAttendancePrompt(slot: ClassSlot, subject: Subject, date: LocalDate) {
        if (!hasPostPermission()) return

        val notifId = notificationIdFor(slot.id, date)
        val deepLinkRoute = Destinations.QuickMark.route(slot.id, date)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            putExtra(NotificationConstants.EXTRA_DEEP_LINK_ROUTE, deepLinkRoute)
            putExtra(NotificationConstants.EXTRA_NOTIFICATION_ID, notifId)
            // Setting a unique URI so each PendingIntent stays distinct in the system cache.
            data = android.net.Uri.parse("studytrack://quickmark/${slot.id}/${date}")
        }
        val pi = PendingIntent.getActivity(
            context,
            NotificationConstants.PROMPT_PI_REQUEST_BASE + notifId.and(0x7FFFF),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val title = "Did you attend ${subject.name}?"
        val endTimeFmt = slot.endTime.format(timeFormatter)
        val body = "Slot ended at $endTimeFmt. Tap to mark."

        val builder = NotificationCompat.Builder(context, NotificationChannelIds.ATTENDANCE_PROMPT)
            .setSmallIcon(R.drawable.ic_attendance_prompt)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)

        try {
            NotificationManagerCompat.from(context).notify(notifId, builder.build())
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "NotificationHelper.showAttendancePrompt")
        }
    }

    /** Cancel a previously-posted attendance prompt. */
    fun cancelAttendancePrompt(slotId: Long, date: LocalDate) {
        try {
            NotificationManagerCompat.from(context)
                .cancel(notificationIdFor(slotId, date))
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "NotificationHelper.cancelAttendancePrompt")
        }
    }

    /**
     * Stable notification id derived from (slotId, date). The same prompt
     * is updated in place if re-posted. Masked to stay positive.
     */
    private fun notificationIdFor(slotId: Long, date: LocalDate): Int {
        val raw = slotId.toInt() xor date.toEpochDay().toInt()
        return raw and 0x7FFFFFFF
    }

    private fun hasPostPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else true
    }
}
