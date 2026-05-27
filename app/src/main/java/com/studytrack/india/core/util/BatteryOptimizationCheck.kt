package com.studytrack.india.core.util

import android.content.Context
import android.os.PowerManager
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.BatteryOptimizationStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Thin wrapper around [PowerManager.isIgnoringBatteryOptimizations].
 *
 * Why a Singleton: the lookup itself is cheap, but having one
 * inject-able owner means the Compose layer can mock it in previews
 * by providing a fake binding.
 *
 * Returns [BatteryOptimizationStatus.UNKNOWN] on PowerManager
 * unavailability — defensive; the UI treats UNKNOWN the same as
 * NOT_IGNORED so the user sees the banner.
 */
@Singleton
class BatteryOptimizationCheck @Inject constructor(
    @ApplicationContext private val context: Context,
    private val crashReporter: CrashReporter
) {

    fun check(): BatteryOptimizationStatus {
        return try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                ?: return BatteryOptimizationStatus.UNKNOWN
            if (pm.isIgnoringBatteryOptimizations(context.packageName)) {
                BatteryOptimizationStatus.IGNORED
            } else {
                BatteryOptimizationStatus.NOT_IGNORED
            }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "BatteryOptimizationCheck.check")
            BatteryOptimizationStatus.UNKNOWN
        }
    }
}
