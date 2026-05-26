package com.studytrack.india.data.geofence

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.ApplicationScope
import com.studytrack.india.domain.usecase.geofence.RegisterAllGeofencesUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var registerAll: RegisterAllGeofencesUseCase
    @Inject lateinit var crashReporter: CrashReporter
    @Inject @ApplicationScope lateinit var appScope: CoroutineScope

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        Timber.i("BootReceiver received action=$action")
        val pending = goAsync()
        appScope.launch {
            try {
                val result = registerAll()
                Timber.i("BootReceiver: registerAll() -> $result")
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "BootReceiver.onReceive action=$action")
            } finally {
                pending.finish()
            }
        }
    }
}
