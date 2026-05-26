package com.studytrack.india.presentation.geofence

data class GeofenceEditUiState(
    val isLoading: Boolean = true,
    val isNew: Boolean = true,
    val subjectName: String = "",
    val name: String = "",
    val latitude: String = "",            // string so user can type "-"
    val longitude: String = "",
    val nameError: String? = null,
    val latitudeError: String? = null,
    val longitudeError: String? = null,
    val isSaving: Boolean = false,
    val isFetchingLocation: Boolean = false,
    val notFound: Boolean = false
)

sealed interface GeofenceEditEvent {
    data object NavigateBack : GeofenceEditEvent
    data class ShowSnackbar(val message: String) : GeofenceEditEvent
    data object RequestFineLocation : GeofenceEditEvent
}
