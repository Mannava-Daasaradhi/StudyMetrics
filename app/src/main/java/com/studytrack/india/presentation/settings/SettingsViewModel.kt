package com.studytrack.india.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.model.WipeResult
import com.studytrack.india.domain.usecase.period.GetActivePeriodUseCase
import com.studytrack.india.domain.usecase.settings.GetAppSettingsUseCase
import com.studytrack.india.domain.usecase.settings.UpdateAttendanceThresholdUseCase
import com.studytrack.india.domain.usecase.settings.UpdateCondonationPercentUseCase
import com.studytrack.india.domain.usecase.settings.UpdateGeofenceRadiusUseCase
import com.studytrack.india.domain.usecase.settings.UpdateNotificationPreferencesUseCase
import com.studytrack.india.domain.usecase.settings.UpdateStudentNameUseCase
import com.studytrack.india.domain.usecase.settings.UpdateStudentProfileUseCase
import com.studytrack.india.domain.usecase.wipe.WipeAllDataUseCase
import com.studytrack.india.domain.repository.GeofenceLocationRepository
import com.studytrack.india.domain.usecase.geofence.RegisterAllGeofencesUseCase
import com.studytrack.india.presentation.geofence.CurrentLocationProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    getAppSettings: GetAppSettingsUseCase,
    getActivePeriod: GetActivePeriodUseCase,
    private val updateName: UpdateStudentNameUseCase,
    private val updateProfile: UpdateStudentProfileUseCase,
    private val updateThreshold: UpdateAttendanceThresholdUseCase,
    private val updateCondonation: UpdateCondonationPercentUseCase,
    private val updateGeofenceRadius: UpdateGeofenceRadiusUseCase,
    private val updateNotificationPrefs: UpdateNotificationPreferencesUseCase,
    private val wipeAllData: WipeAllDataUseCase,
    private val geofenceRepo: GeofenceLocationRepository,
    private val currentLocation: CurrentLocationProvider,
    private val registerAllGeofences: RegisterAllGeofencesUseCase
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        getAppSettings(),
        getActivePeriod(),
        geofenceRepo.observeCampus()
    ) { settings, activePeriod, campus ->
        SettingsUiState(isLoading = false, settings = settings, activePeriod = activePeriod, campus = campus)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(isLoading = true)
    )

    fun onNameChanged(name: String) { viewModelScope.launch { updateName(name) } }
    fun onProfileChanged(profile: StudentProfile) { viewModelScope.launch { updateProfile(profile) } }
    fun onThresholdChanged(threshold: Float) { viewModelScope.launch { updateThreshold(threshold) } }
    fun onCondonationChanged(percent: Float) { viewModelScope.launch { updateCondonation(percent) } }
    fun onGeofenceRadiusChanged(radius: Int) { viewModelScope.launch { updateGeofenceRadius(radius) } }

    fun onNotificationToggle(
        classReminders: Boolean? = null,
        attendanceAlerts: Boolean? = null,
        clinicalReminders: Boolean? = null,
        iaReminders: Boolean? = null
    ) {
        val current = uiState.value.settings ?: return
        viewModelScope.launch {
            updateNotificationPrefs(
                classReminders ?: current.notifyClassReminders,
                attendanceAlerts ?: current.notifyAttendanceAlerts,
                clinicalReminders ?: current.notifyClinicalReminders,
                iaReminders ?: current.notifyIaReminders
            )
        }
    }

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    /** Capture the current GPS fix and store it as the single campus geofence. */
    fun onSetCampusGeofence() {
        viewModelScope.launch {
            val coord = currentLocation.fetchOnce()
            if (coord == null) {
                _messages.send("Couldn't get your location. Grant location permission and turn on GPS, then retry.")
                return@launch
            }
            geofenceRepo.setCampus("Campus", coord.latitude, coord.longitude)
            runCatching { registerAllGeofences() }
            _messages.send("Campus geofence set — auto-marks whichever class is on when you arrive.")
        }
    }

    fun onClearCampusGeofence() {
        viewModelScope.launch {
            geofenceRepo.deleteCampus()
            runCatching { registerAllGeofences() }
            _messages.send("Campus geofence removed.")
        }
    }

    private val _wipeEvents = Channel<WipeResult>(Channel.BUFFERED)
    val wipeEvents = _wipeEvents.receiveAsFlow()

    fun runWipe() {
        viewModelScope.launch { _wipeEvents.send(wipeAllData()) }
    }
}
