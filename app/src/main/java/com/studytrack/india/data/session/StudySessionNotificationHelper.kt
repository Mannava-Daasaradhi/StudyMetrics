package com.studytrack.india.data.session

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.studytrack.india.R
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.StudySessionState
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.NotificationChannelIds
import com.studytrack.india.core.util.NotificationConstants
import com.studytrack.india.core.util.StudySessionConstants
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.MainActivity
import com.studytrack.india.presentation.navigation.Destinations
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudySessionNotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {

    init {
        try { ensureChannel() } catch (t: Throwable) {
            crashReporter.recordCrash(t, "StudySessionNotificationHelper.init")
        }
    }

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            NotificationChannelIds.STUDY_SESSION_TIMER,
            "Study session timer",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = StudySessionConstants.CHANNEL_DESCRIPTION
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
        }
        nm.createNotificationChannel(channel)
    }

    fun build(
        state: StudySessionState,
        subject: Subject?
    ): android.app.Notification {
        val (title, body) = textFor(state, subject)
        val deepLinkRoute = Destinations.StudySession.route()

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            putExtra(NotificationConstants.EXTRA_DEEP_LINK_ROUTE, deepLinkRoute)
        }
        val openPi = PendingIntent.getActivity(
            context,
            StudySessionConstants.PI_REQUEST_BASE,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(
            context, NotificationChannelIds.STUDY_SESSION_TIMER
        )
            .setSmallIcon(R.drawable.ic_study_timer)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setContentIntent(openPi)

        when (state) {
            is StudySessionState.Running -> {
                builder.addAction(
                    0, "Pause",
                    actionPendingIntent(StudySessionServiceCommands.ACTION_PAUSE)
                )
                builder.addAction(
                    0, "Stop",
                    actionPendingIntent(StudySessionServiceCommands.ACTION_STOP)
                )
            }
            is StudySessionState.Paused -> {
                builder.addAction(
                    0, "Resume",
                    actionPendingIntent(StudySessionServiceCommands.ACTION_RESUME)
                )
                builder.addAction(
                    0, "Stop",
                    actionPendingIntent(StudySessionServiceCommands.ACTION_STOP)
                )
            }
            StudySessionState.Idle -> { /* service should not be foreground while Idle */ }
        }
        return builder.build()
    }

    private fun textFor(
        state: StudySessionState,
        subject: Subject?
    ): Pair<String, String> {
        val now = clock.now().toInstant().toEpochMilli()
        val elapsedMs = state.elapsedMs(now)
        val subjectName = subject?.name ?: "General study"
        val timeStr = formatHms(elapsedMs)
        val title = when (state) {
            is StudySessionState.Running -> "Studying — $subjectName"
            is StudySessionState.Paused  -> "Paused — $subjectName"
            StudySessionState.Idle       -> "Study session"
        }
        val body = when (state) {
            is StudySessionState.Paused  -> "$timeStr • Paused, tap to resume"
            else                         -> "$timeStr • tap to view"
        }
        return title to body
    }

    private fun actionPendingIntent(action: String): PendingIntent {
        val intent = Intent(context, StudySessionService::class.java).setAction(action)
        return PendingIntent.getService(
            context,
            StudySessionConstants.PI_REQUEST_BASE + action.hashCode().and(0xFFFF),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun formatHms(ms: Long): String {
        val totalSec = ms / 1000
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return if (h > 0) "%dh %02dm %02ds".format(h, m, s)
        else if (m > 0) "%dm %02ds".format(m, s)
        else "%ds".format(s)
    }
}
