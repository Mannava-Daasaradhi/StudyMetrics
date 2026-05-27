package com.studytrack.india.core.model

/**
 * Three-valued result of querying the system battery-whitelist for
 * the app's package.
 *
 *   - IGNORED      — app is on the whitelist (good — workers run)
 *   - NOT_IGNORED  — app is being optimized (bad — workers may stall)
 *   - UNKNOWN      — query failed (defensive; treat as NOT_IGNORED in UI)
 */
enum class BatteryOptimizationStatus {
    IGNORED,
    NOT_IGNORED,
    UNKNOWN
}
