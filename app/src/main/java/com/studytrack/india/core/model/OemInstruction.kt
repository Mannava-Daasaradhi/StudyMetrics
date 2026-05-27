package com.studytrack.india.core.model

/**
 * A single brand's instruction set: identification, optional UI
 * subtitle, and an ordered list of steps the user should walk
 * through.
 */
data class OemInstruction(
    val brand: OemBrand,
    val subtitle: String,
    val steps: List<OemStep>
)

/**
 * One actionable step. Each step has plain-text guidance and an
 * optional [intentTarget] that the screen tries to launch via
 * [Intent] with `setComponent(...)`. When `resolveActivity()` returns
 * null on the user's device (most likely on a different OS version
 * than the catalog was authored against), the screen falls back to
 * [fallbackIntentAction] — usually `android.provider.Settings
 * .ACTION_APPLICATION_DETAILS_SETTINGS` — keyed to the app's package.
 */
data class OemStep(
    val text: String,
    val intentTarget: OemIntentTarget? = null,
    val fallbackIntentAction: String? = null
)

/**
 * A manufacturer-specific component address. Both [packageName] and
 * [className] must be set; the catalog hard-codes them per OEM.
 */
data class OemIntentTarget(
    val packageName: String,
    val className: String
)
