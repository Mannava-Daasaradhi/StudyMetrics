package com.studytrack.india.presentation.notifications

import android.app.NotificationManager
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.util.NotificationChannelIds
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.usecase.notification.UpdateChannelEnabledUseCase
import com.studytrack.india.presentation.permissions.NotificationPermissionUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationsSettingsViewModel @Inject constructor(
    private val appSettings: AppSettingsRepository,
    private val updateChannelEnabled: UpdateChannelEnabledUseCase,
    private val crashReporter: CrashReporter,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(NotificationsSettingsUiState())
    val state: StateFlow<NotificationsSettingsUiState> = _state.asStateFlow()

    private val _events = Channel<NotificationsSettingsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            appSettings.observe().collectLatest { settings ->
                if (settings == null) return@collectLatest
                val rows = buildRows(settings.studentProfile, settings)
                val perm = NotificationPermissionUtil.snapshot(context)
                _state.update {
                    it.copy(
                        isLoading = false,
                        studentProfile = settings.studentProfile,
                        postPermissionGranted = perm.granted,
                        postPermissionShouldShowRationale = perm.shouldShowRationale,
                        rows = rows
                    )
                }
            }
        }
    }

    fun onToggle(channelId: String, enabled: Boolean) {
        viewModelScope.launch {
            try {
                updateChannelEnabled(channelId, enabled)
            } catch (t: Throwable) {
                crashReporter.recordCrash(t,
                    "NotificationsSettingsViewModel.onToggle $channelId=$enabled")
            }
        }
    }

    fun onOpenSystemSettings(channelId: String) {
        _events.trySend(NotificationsSettingsEvent.OpenSystemChannelSettings(channelId))
    }

    fun onRequestPermission() {
        _events.trySend(NotificationsSettingsEvent.RequestPostPermission)
    }

    private fun buildRows(
        profile: StudentProfile,
        settings: com.studytrack.india.domain.model.AppSettings
    ): List<ChannelRowState> {
        val nm = context.getSystemService(NotificationManager::class.java)
        fun importanceLabel(id: String): String {
            val imp = nm?.getNotificationChannel(id)?.importance ?: -1
            return when (imp) {
                NotificationManager.IMPORTANCE_HIGH, NotificationManager.IMPORTANCE_MAX -> "High"
                NotificationManager.IMPORTANCE_DEFAULT -> "Default"
                NotificationManager.IMPORTANCE_LOW -> "Low"
                NotificationManager.IMPORTANCE_MIN -> "Minimum"
                NotificationManager.IMPORTANCE_NONE -> "Off"
                else -> "—"
            }
        }
        val isMedical = profile == StudentProfile.MEDICAL
        return listOf(
            ChannelRowState(
                NotificationChannelIds.CLASS_REMINDER,
                "Class reminders",
                "15-min heads-up before each scheduled class",
                settings.classReminderEnabled, true,
                importanceLabel(NotificationChannelIds.CLASS_REMINDER)
            ),
            ChannelRowState(
                NotificationChannelIds.IA_COUNTDOWN,
                "IA countdown",
                "3-day countdown for each internal assessment",
                settings.iaCountdownEnabled, true,
                importanceLabel(NotificationChannelIds.IA_COUNTDOWN)
            ),
            ChannelRowState(
                NotificationChannelIds.ATTENDANCE_PROMPT,
                "Did-you-attend prompts",
                "5-min reminder after each class to mark attendance",
                settings.attendancePromptEnabled, true,
                importanceLabel(NotificationChannelIds.ATTENDANCE_PROMPT)
            ),
            ChannelRowState(
                NotificationChannelIds.DAILY_ATTENDANCE_ALERT,
                "Daily 08:00 attendance summary",
                "Daily alert if any subject is below your threshold",
                settings.dailyAttendanceAlertEnabled, true,
                importanceLabel(NotificationChannelIds.DAILY_ATTENDANCE_ALERT)
            ),
            ChannelRowState(
                NotificationChannelIds.CLINICAL_POSTING,
                "Clinical posting hours",
                "Daily 07:30 reminder for medical clinical-posting shortfalls",
                settings.clinicalPostingReminderEnabled, true,
                importanceLabel(NotificationChannelIds.CLINICAL_POSTING),
                visible = isMedical
            ),
            ChannelRowState(
                NotificationChannelIds.STUDY_SESSION_TIMER,
                "Study session timer",
                "Always on while a session is active. Stop the session to silence.",
                enabledInApp = true,
                isToggleable = false,
                systemImportanceLabel = importanceLabel(NotificationChannelIds.STUDY_SESSION_TIMER)
            )
        ).filter { it.visible }
    }
}
