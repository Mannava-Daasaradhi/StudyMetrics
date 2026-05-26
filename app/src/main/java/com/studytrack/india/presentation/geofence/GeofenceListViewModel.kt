package com.studytrack.india.presentation.geofence

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.data.geofence.PlayServicesAvailability
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.geofence.DeleteGeofenceLocationUseCase
import com.studytrack.india.domain.usecase.geofence.GeofenceSaveResult
import com.studytrack.india.domain.usecase.geofence.GetGeofencesForSubjectUseCase
import com.studytrack.india.domain.usecase.geofence.RegisterAllGeofencesUseCase
import com.studytrack.india.presentation.navigation.Destinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GeofenceListViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val getGeofences: GetGeofencesForSubjectUseCase,
    private val deleteGeofence: DeleteGeofenceLocationUseCase,
    private val registerAll: RegisterAllGeofencesUseCase,
    private val subjectRepo: SubjectRepository,
    private val playServices: PlayServicesAvailability
) : ViewModel() {

    private val subjectId: Long = checkNotNull(savedState[Destinations.GeofenceList.ARG_SUBJECT_ID])

    private val _events = MutableSharedFlow<GeofenceListEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<GeofenceListEvent> = _events.asSharedFlow()

    private val _internal = MutableStateFlow(GeofenceListUiState())

    val state: StateFlow<GeofenceListUiState> = combine(
        _internal,
        subjectRepo.observeById(subjectId),
        getGeofences(subjectId)
    ) { internal, subject, locations ->
        internal.copy(
            isLoading = false,
            subject = subject,
            locations = locations,
            notFound = subject == null,
            playServicesAvailable = playServices.isAvailable(),
            hasFineLocation = playServices.hasFineLocationPermission(),
            hasBackgroundLocation = playServices.hasBackgroundLocationPermission()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GeofenceListUiState())

    fun onAdd() {
        viewModelScope.launch { _events.emit(GeofenceListEvent.OpenEdit(subjectId, null)) }
    }

    fun onEdit(id: Long) {
        viewModelScope.launch { _events.emit(GeofenceListEvent.OpenEdit(subjectId, id)) }
    }

    fun onDelete(id: Long) {
        viewModelScope.launch {
            when (val r = deleteGeofence(id)) {
                is GeofenceSaveResult.Success -> _events.emit(GeofenceListEvent.ShowSnackbar("Deleted"))
                is GeofenceSaveResult.NotFound -> _events.emit(GeofenceListEvent.ShowSnackbar("Already deleted"))
                is GeofenceSaveResult.Error -> _events.emit(GeofenceListEvent.ShowSnackbar(r.message))
                else -> Unit
            }
        }
    }

    fun onReregister() {
        viewModelScope.launch {
            _internal.update { it.copy(isReregistering = true) }
            val result = registerAll()
            _internal.update { it.copy(isReregistering = false) }
            val msg = when (result) {
                is RegisterAllGeofencesUseCase.Result.Success ->
                    "Re-registered ${result.registered} location(s)"
                is RegisterAllGeofencesUseCase.Result.EmptySet -> "No locations to register"
                is RegisterAllGeofencesUseCase.Result.PlayServicesUnavailable ->
                    "Google Play Services unavailable"
                is RegisterAllGeofencesUseCase.Result.PermissionMissing ->
                    "Background location permission required"
                is RegisterAllGeofencesUseCase.Result.Failed -> "Failed: ${result.message}"
            }
            _events.emit(GeofenceListEvent.ShowSnackbar(msg))
        }
    }
}
