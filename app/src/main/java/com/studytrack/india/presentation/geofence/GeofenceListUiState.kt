package com.studytrack.india.presentation.geofence

import com.studytrack.india.domain.model.GeofenceLocation
import com.studytrack.india.domain.model.Subject

data class GeofenceListUiState(
    val isLoading: Boolean = true,
    val subject: Subject? = null,
    val locations: List<GeofenceLocation> = emptyList(),
    val notFound: Boolean = false,
    val playServicesAvailable: Boolean = true,
    val hasFineLocation: Boolean = false,
    val hasBackgroundLocation: Boolean = false,
    val isReregistering: Boolean = false,
    val transientMessage: String? = null
)

sealed interface GeofenceListEvent {
    data class OpenEdit(val subjectId: Long, val geofenceId: Long?) : GeofenceListEvent
    data class ShowSnackbar(val message: String) : GeofenceListEvent
}
