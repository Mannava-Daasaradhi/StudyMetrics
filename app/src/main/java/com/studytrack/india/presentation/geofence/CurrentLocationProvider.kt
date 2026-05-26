package com.studytrack.india.presentation.geofence

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationToken
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Single-shot location fetch via FusedLocationProviderClient. Used ONLY by
 * GeofenceEditScreen's "Use current location" button.
 *
 * Why single-shot (rule #6): a LocationListener or LocationCallback would
 * receive continuous updates and is forbidden by the architecture. The
 * getCurrentLocation API is a one-time fetch with an OS-managed cancellation
 * token — by design, it cannot leak into continuous tracking.
 *
 * Returns null if:
 *   - ACCESS_FINE_LOCATION is not granted
 *   - The OS cannot determine a location within the API's default timeout
 *
 * The caller must show an explanation and re-request permission in either
 * case.
 */
@Singleton
class CurrentLocationProvider @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val client: FusedLocationProviderClient
) {

    data class Coord(val latitude: Double, val longitude: Double, val accuracyMeters: Float)

    @SuppressLint("MissingPermission")
    suspend fun fetchOnce(): Coord? {
        if (ContextCompat.checkSelfPermission(
                appContext, Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) return null

        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setMaxUpdateAgeMillis(0)  // force fresh fix
            .build()

        val cts = CancellationTokenSource()
        val token: CancellationToken = cts.token

        return suspendCancellableCoroutine { cont ->
            cont.invokeOnCancellation { cts.cancel() }
            client.getCurrentLocation(request, token)
                .addOnSuccessListener { loc ->
                    cont.resume(loc?.let { Coord(it.latitude, it.longitude, it.accuracy) })
                }
                .addOnFailureListener { cont.resume(null) }
        }
    }
}
