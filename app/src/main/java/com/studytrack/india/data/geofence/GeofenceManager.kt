package com.studytrack.india.data.geofence

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.GeofenceConstants
import com.studytrack.india.domain.model.GeofenceLocation
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class GeofenceManager @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val client: GeofencingClient,
    private val crashReporter: CrashReporter
) {

    private val pendingIntent: PendingIntent by lazy {
        val intent = Intent(appContext, GeofenceBroadcastReceiver::class.java).apply {
            action = GeofenceConstants.ACTION_GEOFENCE_EVENT
            `package` = appContext.packageName
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        PendingIntent.getBroadcast(appContext, GeofenceConstants.GEOFENCE_PI_REQUEST_CODE, intent, flags)
    }

    @SuppressLint("MissingPermission")
    suspend fun add(locations: List<GeofenceLocation>, radiusMeters: Int) {
        if (!hasFineLocation()) {
            Timber.w("GeofenceManager.add called without ACCESS_FINE_LOCATION — silently skipped")
            return
        }
        if (locations.isEmpty()) return

        val geofences = locations.map { loc ->
            Geofence.Builder()
                .setRequestId(loc.id.toString())
                .setCircularRegion(loc.latitude, loc.longitude, radiusMeters.toFloat())
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
                .build()
        }

        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofences(geofences)
            .build()

        suspendCancellableCoroutine<Unit> { cont ->
            client.addGeofences(request, pendingIntent)
                .addOnSuccessListener {
                    Timber.i("GeofenceManager registered ${geofences.size} fences @ ${radiusMeters}m")
                    cont.resume(Unit)
                }
                .addOnFailureListener { e ->
                    crashReporter.recordCrash(e, "GeofenceManager.add count=${geofences.size}")
                    cont.resumeWithException(e)
                }
        }
    }

    suspend fun remove(ids: List<Long>) {
        if (ids.isEmpty()) return
        val requestIds = ids.map { it.toString() }
        suspendCancellableCoroutine<Unit> { cont ->
            client.removeGeofences(requestIds)
                .addOnSuccessListener {
                    Timber.i("GeofenceManager removed ${requestIds.size} fences")
                    cont.resume(Unit)
                }
                .addOnFailureListener { e ->
                    crashReporter.recordCrash(e, "GeofenceManager.remove ids=$ids")
                    cont.resumeWithException(e)
                }
        }
    }

    suspend fun removeAll() {
        suspendCancellableCoroutine<Unit> { cont ->
            client.removeGeofences(pendingIntent)
                .addOnSuccessListener {
                    Timber.i("GeofenceManager removed ALL fences via PendingIntent")
                    cont.resume(Unit)
                }
                .addOnFailureListener { e ->
                    // Not fatal — fence set was likely already empty.
                    Timber.w(e, "GeofenceManager.removeAll: ignoring (likely no fences registered)")
                    cont.resume(Unit)
                }
        }
    }

    private fun hasFineLocation(): Boolean = ContextCompat.checkSelfPermission(
        appContext, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
}
