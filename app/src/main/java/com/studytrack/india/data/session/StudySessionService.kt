package com.studytrack.india.data.session

import android.annotation.SuppressLint
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationManagerCompat
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.StudySessionState
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.StudySessionConstants
import com.studytrack.india.domain.repository.StudySessionRepository
import com.studytrack.india.domain.repository.SubjectRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class StudySessionService : Service() {

    @Inject lateinit var repo: StudySessionRepository
    @Inject lateinit var subjectRepo: SubjectRepository
    @Inject lateinit var stateHolder: StudySessionTickStateHolder
    @Inject lateinit var notifications: StudySessionNotificationHelper
    @Inject lateinit var clock: IndianClock
    @Inject lateinit var crashReporter: CrashReporter

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            when (intent?.action) {
                StudySessionServiceCommands.ACTION_START -> startSession(
                    intent.getLongExtra(StudySessionConstants.EXTRA_SESSION_ID, -1L)
                )
                StudySessionServiceCommands.ACTION_PAUSE  -> pauseSession()
                StudySessionServiceCommands.ACTION_RESUME -> resumeSession()
                StudySessionServiceCommands.ACTION_STOP   -> stopSession(commitRow = true)
                StudySessionServiceCommands.ACTION_CANCEL -> stopSession(commitRow = false)
                else -> stopSession(commitRow = false)
            }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "StudySessionService.onStartCommand action=${intent?.action}")
            stopSession(commitRow = false)
        }
        return START_REDELIVER_INTENT
    }

    private fun startSession(sessionId: Long) {
        if (sessionId <= 0) { stopSelf(); return }
        scope.launch {
            val row = repo.getById(sessionId) ?: run { stopSelfSafely(); return@launch }
            val initial = StudySessionState.Running(
                id = row.id,
                subject = row.subjectId,
                startTimeMs = row.startTimeMs,
                accumulatedPauseMs = row.pauseAccumulatedMs
            )
            stateHolder.set(initial)
            startForegroundCompat(initial, row.subjectId)
            launchTickLoop()
        }
    }

    private fun pauseSession() {
        val curr = stateHolder.current()
        if (curr !is StudySessionState.Running) return
        val nowMs = clock.now().toInstant().toEpochMilli()
        val paused = StudySessionState.Paused(
            id = curr.id,
            subject = curr.subject,
            startTimeMs = curr.startTimeMs,
            accumulatedPauseMs = curr.accumulatedPauseMs,
            pausedAtMs = nowMs
        )
        stateHolder.set(paused)
        tickJob?.cancel()
        renderNotification(paused)
    }

    private fun resumeSession() {
        val curr = stateHolder.current()
        if (curr !is StudySessionState.Paused) return
        val nowMs = clock.now().toInstant().toEpochMilli()
        val pauseDelta = (nowMs - curr.pausedAtMs).coerceAtLeast(0L)
        val newAccum = curr.accumulatedPauseMs + pauseDelta
        scope.launch {
            try {
                repo.getById(curr.id)?.let { existing ->
                    repo.update(existing.copy(
                        pauseAccumulatedMs = newAccum,
                        updatedAt = nowMs
                    ))
                }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudySessionService.resumeSession.persist")
            }
        }
        val running = StudySessionState.Running(
            id = curr.id,
            subject = curr.subject,
            startTimeMs = curr.startTimeMs,
            accumulatedPauseMs = newAccum
        )
        stateHolder.set(running)
        renderNotification(running)
        launchTickLoop()
    }

    private fun stopSession(commitRow: Boolean) {
        val curr = stateHolder.current()
        tickJob?.cancel()
        scope.launch {
            try {
                if (curr is StudySessionState.Running || curr is StudySessionState.Paused) {
                    val nowMs = clock.now().toInstant().toEpochMilli()
                    val sessionId = curr.sessionId ?: -1L
                    val row = repo.getById(sessionId)
                    if (row != null) {
                        val finalAccum = if (curr is StudySessionState.Paused) {
                            val pauseDelta = (nowMs - curr.pausedAtMs).coerceAtLeast(0L)
                            row.pauseAccumulatedMs + pauseDelta
                        } else row.pauseAccumulatedMs

                        if (commitRow) {
                            repo.update(row.copy(
                                endTimeMs = nowMs,
                                pauseAccumulatedMs = finalAccum,
                                updatedAt = nowMs
                            ))
                        } else {
                            val elapsed = nowMs - row.startTimeMs
                            if (elapsed <= StudySessionConstants.CANCEL_GRACE_WINDOW_MS) {
                                repo.deleteById(row.id)
                            } else {
                                repo.update(row.copy(
                                    endTimeMs = nowMs,
                                    pauseAccumulatedMs = finalAccum,
                                    updatedAt = nowMs
                                ))
                            }
                        }
                    }
                }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudySessionService.stopSession")
            } finally {
                stateHolder.clear()
                stopSelfSafely()
            }
        }
    }

    private fun stopSelfSafely() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "StudySessionService.stopForeground")
        }
        try {
            NotificationManagerCompat.from(this)
                .cancel(StudySessionConstants.NOTIFICATION_ID)
        } catch (_: Throwable) { /* swallow */ }
        stopSelf()
    }

    private fun launchTickLoop() {
        tickJob?.cancel()
        tickJob = scope.launch {
            while (isActive) {
                val curr = stateHolder.current()
                if (curr !is StudySessionState.Running) break
                renderNotification(curr)
                delay(StudySessionConstants.TICK_INTERVAL_MS)
            }
        }
    }

    @SuppressLint("MissingPermission") // Foreground service; startForeground() grants notification display privilege.
    private fun renderNotification(state: StudySessionState) {
        scope.launch {
            try {
                val subjectId = state.subjectId
                val subject = subjectId?.let { subjectRepo.getById(it) }
                val notif = notifications.build(state, subject)
                NotificationManagerCompat.from(this@StudySessionService).notify(
                    StudySessionConstants.NOTIFICATION_ID, notif
                )
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudySessionService.renderNotification")
            }
        }
    }

    private fun startForegroundCompat(state: StudySessionState, subjectId: Long?) {
        scope.launch {
            try {
                val subject = subjectId?.let { subjectRepo.getById(it) }
                val notif = notifications.build(state, subject)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        StudySessionConstants.NOTIFICATION_ID,
                        notif,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                    )
                } else {
                    startForeground(StudySessionConstants.NOTIFICATION_ID, notif)
                }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudySessionService.startForegroundCompat")
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
