package com.studytrack.india.data.geofence

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.ApplicationScope
import com.studytrack.india.domain.usecase.geofence.HandleGeofenceTriggerUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class GeofenceBroadcastReceiver : BroadcastReceiver() {

    @Inject lateinit var handleTrigger: HandleGeofenceTriggerUseCase
    @Inject lateinit var crashReporter: CrashReporter
    @Inject @ApplicationScope lateinit var appScope: CoroutineScope

    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        appScope.launch {
            try {
                val event = GeofencingEvent.fromIntent(intent)
                if (event == null) {
                    Timber.w("GeofenceBroadcastReceiver: null GeofencingEvent — dropping")
                    return@launch
                }
                if (event.hasError()) {
                    crashReporter.recordCrash(
                        IllegalStateException("Geofencing error code: ${event.errorCode}"),
                        "GeofenceBroadcastReceiver.onReceive"
                    )
                    return@launch
                }
                if (event.geofenceTransition != Geofence.GEOFENCE_TRANSITION_ENTER) {
                    Timber.d("GeofenceBroadcastReceiver: ignoring transition=${event.geofenceTransition}")
                    return@launch
                }
                val triggering = event.triggeringGeofences.orEmpty()
                Timber.i("GeofenceBroadcastReceiver: ENTER on ${triggering.size} fence(s)")
                triggering.forEach { gf ->
                    val gfId = gf.requestId.toLongOrNull()
                    if (gfId == null) {
                        Timber.w("Geofence ENTER for non-numeric requestId='${gf.requestId}' — dropping")
                        return@forEach
                    }
                    val result = handleTrigger(gfId)
                    Timber.i("HandleGeofenceTriggerUseCase($gfId) -> $result")
                }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "GeofenceBroadcastReceiver.onReceive")
            } finally {
                pending.finish()
            }
        }
    }
}
