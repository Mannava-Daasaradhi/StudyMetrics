package com.studytrack.india.domain.usecase.geofence

sealed interface GeofenceSaveResult {
    data class Success(val locationId: Long) : GeofenceSaveResult
    data object SubjectNotFound : GeofenceSaveResult
    data object NameRequired : GeofenceSaveResult
    data object DuplicateName : GeofenceSaveResult
    data object InvalidLatitude : GeofenceSaveResult
    data object InvalidLongitude : GeofenceSaveResult
    data object NotFound : GeofenceSaveResult
    data class Error(val message: String) : GeofenceSaveResult
}
