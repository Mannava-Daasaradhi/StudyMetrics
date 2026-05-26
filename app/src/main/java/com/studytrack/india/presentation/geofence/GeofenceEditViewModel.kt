package com.studytrack.india.presentation.geofence

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.data.geofence.PlayServicesAvailability
import com.studytrack.india.domain.repository.GeofenceLocationRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.geofence.CreateGeofenceLocationUseCase
import com.studytrack.india.domain.usecase.geofence.GeofenceSaveResult
import com.studytrack.india.domain.usecase.geofence.UpdateGeofenceLocationUseCase
import com.studytrack.india.presentation.navigation.Destinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GeofenceEditViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val create: CreateGeofenceLocationUseCase,
    private val update: UpdateGeofenceLocationUseCase,
    private val repo: GeofenceLocationRepository,
    private val subjectRepo: SubjectRepository,
    private val currentLocationProvider: CurrentLocationProvider,
    private val playServices: PlayServicesAvailability
) : ViewModel() {

    private val subjectId: Long = checkNotNull(savedState[Destinations.GeofenceEdit.ARG_SUBJECT_ID])
    private val geofenceId: Long? =
        savedState.get<Long>(Destinations.GeofenceEdit.ARG_GEOFENCE_ID)?.takeIf { it > 0L }

    private val _state = MutableStateFlow(GeofenceEditUiState(isNew = geofenceId == null))
    val state: StateFlow<GeofenceEditUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<GeofenceEditEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<GeofenceEditEvent> = _events.asSharedFlow()

    init { load() }

    private fun load() {
        viewModelScope.launch {
            val subject = subjectRepo.getById(subjectId)
            if (subject == null) {
                _state.update { it.copy(isLoading = false, notFound = true) }
                return@launch
            }
            if (geofenceId == null) {
                _state.update {
                    it.copy(isLoading = false, isNew = true, subjectName = subject.name)
                }
            } else {
                val existing = repo.getById(geofenceId)
                if (existing == null) {
                    _state.update { it.copy(isLoading = false, notFound = true) }
                } else {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isNew = false,
                            subjectName = subject.name,
                            name = existing.name,
                            latitude = existing.latitude.toString(),
                            longitude = existing.longitude.toString()
                        )
                    }
                }
            }
        }
    }

    fun onNameChange(v: String) {
        _state.update { it.copy(name = v.take(60), nameError = null) }
    }
    fun onLatitudeChange(v: String) {
        if (isValidDecimal(v)) _state.update { it.copy(latitude = v.take(12), latitudeError = null) }
    }
    fun onLongitudeChange(v: String) {
        if (isValidDecimal(v)) _state.update { it.copy(longitude = v.take(12), longitudeError = null) }
    }

    private fun isValidDecimal(v: String): Boolean {
        if (v.isEmpty()) return true
        if (v == "-" || v == "." || v == "-.") return true
        return v.matches(Regex("-?\\d{0,3}(\\.\\d{0,8})?"))
    }

    fun onUseCurrentLocation() {
        if (!playServices.hasFineLocationPermission()) {
            viewModelScope.launch { _events.emit(GeofenceEditEvent.RequestFineLocation) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isFetchingLocation = true) }
            val coord = currentLocationProvider.fetchOnce()
            _state.update { it.copy(isFetchingLocation = false) }
            if (coord == null) {
                _events.emit(GeofenceEditEvent.ShowSnackbar("Couldn't get location. Check GPS and try again."))
            } else {
                _state.update {
                    it.copy(
                        latitude = "%.6f".format(coord.latitude),
                        longitude = "%.6f".format(coord.longitude),
                        latitudeError = null, longitudeError = null
                    )
                }
                _events.emit(
                    GeofenceEditEvent.ShowSnackbar(
                        "Captured (accuracy ±${coord.accuracyMeters.toInt()}m)"
                    )
                )
            }
        }
    }

    fun onSave() {
        val s = _state.value
        val lat = s.latitude.toDoubleOrNull()
        val lng = s.longitude.toDoubleOrNull()
        _state.update {
            it.copy(
                nameError = if (s.name.trim().isEmpty()) "Required" else null,
                latitudeError = if (lat == null) "Required" else null,
                longitudeError = if (lng == null) "Required" else null
            )
        }
        if (_state.value.nameError != null || lat == null || lng == null) return

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            val result = if (geofenceId == null) {
                create(subjectId, s.name, lat, lng)
            } else {
                update(geofenceId, s.name, lat, lng)
            }
            _state.update { it.copy(isSaving = false) }
            when (result) {
                is GeofenceSaveResult.Success -> _events.emit(GeofenceEditEvent.NavigateBack)
                is GeofenceSaveResult.NameRequired ->
                    _state.update { it.copy(nameError = "Required") }
                is GeofenceSaveResult.DuplicateName ->
                    _state.update { it.copy(nameError = "Name already used for this subject") }
                is GeofenceSaveResult.InvalidLatitude ->
                    _state.update { it.copy(latitudeError = "Must be between -90 and 90") }
                is GeofenceSaveResult.InvalidLongitude ->
                    _state.update { it.copy(longitudeError = "Must be between -180 and 180") }
                is GeofenceSaveResult.SubjectNotFound, is GeofenceSaveResult.NotFound ->
                    _events.emit(GeofenceEditEvent.ShowSnackbar("Subject or location no longer exists"))
                is GeofenceSaveResult.Error ->
                    _events.emit(GeofenceEditEvent.ShowSnackbar(result.message))
            }
        }
    }
}
