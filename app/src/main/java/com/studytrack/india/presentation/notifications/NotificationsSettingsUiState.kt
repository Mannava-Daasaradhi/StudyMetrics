package com.studytrack.india.presentation.notifications

import com.studytrack.india.core.model.StudentProfile

data class NotificationsSettingsUiState(
    val isLoading: Boolean = true,
    val postPermissionGranted: Boolean = true,
    val postPermissionShouldShowRationale: Boolean = false,
    val studentProfile: StudentProfile = StudentProfile.ENGINEERING,
    val rows: List<ChannelRowState> = emptyList()
)

data class ChannelRowState(
    val channelId: String,
    val displayName: String,
    val description: String,
    val enabledInApp: Boolean,
    val isToggleable: Boolean,
    val systemImportanceLabel: String,
    val visible: Boolean = true
)

sealed interface NotificationsSettingsEvent {
    data object NavigateBack : NotificationsSettingsEvent
    data class OpenSystemChannelSettings(val channelId: String) : NotificationsSettingsEvent
    data object RequestPostPermission : NotificationsSettingsEvent
}
