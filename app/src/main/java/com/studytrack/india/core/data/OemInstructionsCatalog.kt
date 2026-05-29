package com.studytrack.india.core.data

import com.studytrack.india.core.model.OemBrand
import com.studytrack.india.core.model.OemInstruction
import com.studytrack.india.core.model.OemIntentTarget
import com.studytrack.india.core.model.OemStep

/**
 * Hardcoded per-OEM walkthrough instructions. Updated by bumping the
 * app version — no remote config.
 *
 * Component names are best-effort: they correspond to common
 * activity classes the manufacturer ships, but vary by OS version.
 * Each step's `fallbackIntentAction` is the safety net for when
 * `PackageManager.resolveActivity(component)` returns null on the
 * user's device. The Compose layer chains: try component → fallback
 * action → app details settings.
 *
 * Adding a new brand:
 *   1. Add a value to [OemBrand].
 *   2. Add a detection rule to [com.studytrack.india.core.util.OemDetection].
 *   3. Add an entry to [INSTRUCTIONS] below.
 *
 * The catalog is sorted by user-base prevalence in India (per
 * Counterpoint Research / Canalys market-share data 2024–2026).
 * Reorder freely — display order on the screen is determined by
 * the matched brand, not catalog position.
 */
object OemInstructionsCatalog {

    val INSTRUCTIONS: Map<OemBrand, OemInstruction> = mapOf(

        OemBrand.XIAOMI to OemInstruction(
            brand = OemBrand.XIAOMI,
            subtitle = "MIUI / HyperOS",
            steps = listOf(
                OemStep(
                    text = "Open Settings → Apps → Manage apps → StudyMetrics → Autostart. Turn it ON.",
                    intentTarget = OemIntentTarget(
                        "com.miui.securitycenter",
                        "com.miui.permcenter.autostart.AutoStartManagementActivity"
                    ),
                    fallbackIntentAction = "android.settings.APPLICATION_DETAILS_SETTINGS"
                ),
                OemStep(
                    text = "In the same Settings screen, tap 'Battery saver' → set to 'No restrictions'.",
                    fallbackIntentAction = "android.settings.APPLICATION_DETAILS_SETTINGS"
                ),
                OemStep(
                    text = "Open the Recents view and tap-and-hold StudyMetrics's preview → tap the lock icon. " +
                           "This prevents MIUI's task killer from sweeping the app.",
                    intentTarget = null
                ),
                OemStep(
                    text = "Settings → Battery → App battery saver → StudyMetrics → 'No restrictions'.",
                    intentTarget = OemIntentTarget(
                        "com.miui.powerkeeper",
                        "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"
                    ),
                    fallbackIntentAction = "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"
                )
            )
        ),

        OemBrand.SAMSUNG to OemInstruction(
            brand = OemBrand.SAMSUNG,
            subtitle = "One UI",
            steps = listOf(
                OemStep(
                    text = "Settings → Battery and device care → Battery → Background usage limits → " +
                           "'Sleeping apps' / 'Deep sleeping apps' — remove StudyMetrics if listed.",
                    intentTarget = OemIntentTarget(
                        "com.samsung.android.lool",
                        "com.samsung.android.sm.ui.battery.BatteryActivity"
                    ),
                    fallbackIntentAction = "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"
                ),
                OemStep(
                    text = "Same screen → 'Never sleeping apps' → Add StudyMetrics.",
                    fallbackIntentAction = "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"
                ),
                OemStep(
                    text = "Settings → Apps → StudyMetrics → Battery → set to 'Unrestricted'.",
                    fallbackIntentAction = "android.settings.APPLICATION_DETAILS_SETTINGS"
                )
            )
        ),

        OemBrand.REALME to OemInstruction(
            brand = OemBrand.REALME,
            subtitle = "Realme UI / ColorOS",
            steps = listOf(
                OemStep(
                    text = "Settings → App management → App list → StudyMetrics → Allow auto launch.",
                    intentTarget = OemIntentTarget(
                        "com.coloros.safecenter",
                        "com.coloros.safecenter.permission.startup.StartupAppListActivity"
                    ),
                    fallbackIntentAction = "android.settings.APPLICATION_DETAILS_SETTINGS"
                ),
                OemStep(
                    text = "Settings → Battery → App battery management → StudyMetrics → " +
                           "Allow background activity + Allow auto-launch.",
                    intentTarget = OemIntentTarget(
                        "com.coloros.oppoguardelf",
                        "com.coloros.powermanager.fuelgaue.PowerUsageModelActivity"
                    ),
                    fallbackIntentAction = "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"
                )
            )
        ),

        OemBrand.OPPO to OemInstruction(
            brand = OemBrand.OPPO,
            subtitle = "ColorOS",
            steps = listOf(
                OemStep(
                    text = "Settings → Privacy → Startup manager → enable StudyMetrics.",
                    intentTarget = OemIntentTarget(
                        "com.coloros.safecenter",
                        "com.coloros.safecenter.permission.startup.StartupAppListActivity"
                    ),
                    fallbackIntentAction = "android.settings.APPLICATION_DETAILS_SETTINGS"
                ),
                OemStep(
                    text = "Settings → Battery → Power saving → App battery management → StudyMetrics → " +
                           "Allow background activity + Auto launch.",
                    fallbackIntentAction = "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"
                ),
                OemStep(
                    text = "Long-press StudyMetrics's recent-task card → tap the lock icon.",
                    intentTarget = null
                )
            )
        ),

        OemBrand.VIVO to OemInstruction(
            brand = OemBrand.VIVO,
            subtitle = "FuntouchOS / OriginOS",
            steps = listOf(
                OemStep(
                    text = "Settings → Battery → Background power consumption → StudyMetrics → Allow.",
                    intentTarget = OemIntentTarget(
                        "com.iqoo.secure",
                        "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager"
                    ),
                    fallbackIntentAction = "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"
                ),
                OemStep(
                    text = "Settings → More settings → Permission manager → Autostart → enable StudyMetrics.",
                    intentTarget = OemIntentTarget(
                        "com.vivo.permissionmanager",
                        "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"
                    ),
                    fallbackIntentAction = "android.settings.APPLICATION_DETAILS_SETTINGS"
                )
            )
        ),

        OemBrand.ONEPLUS to OemInstruction(
            brand = OemBrand.ONEPLUS,
            subtitle = "OxygenOS",
            steps = listOf(
                OemStep(
                    text = "Settings → Battery → Battery optimization → StudyMetrics → Don't optimize.",
                    fallbackIntentAction = "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"
                ),
                OemStep(
                    text = "Settings → Apps → StudyMetrics → Battery → Allow background activity.",
                    fallbackIntentAction = "android.settings.APPLICATION_DETAILS_SETTINGS"
                ),
                OemStep(
                    text = "Settings → Apps → Special access → Auto-launch → enable StudyMetrics.",
                    intentTarget = OemIntentTarget(
                        "com.oneplus.security",
                        "com.oneplus.security.chainlaunch.view.ChainLaunchAppListActivity"
                    ),
                    fallbackIntentAction = "android.settings.APPLICATION_DETAILS_SETTINGS"
                )
            )
        ),

        OemBrand.MOTOROLA to OemInstruction(
            brand = OemBrand.MOTOROLA,
            subtitle = "My UX (close-to-stock)",
            steps = listOf(
                OemStep(
                    text = "Settings → Battery → Battery optimization → StudyMetrics → Don't optimize.",
                    fallbackIntentAction = "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"
                ),
                OemStep(
                    text = "Settings → Apps → StudyMetrics → Mobile data and Wi-Fi → Background data ON.",
                    fallbackIntentAction = "android.settings.APPLICATION_DETAILS_SETTINGS"
                )
            )
        ),

        OemBrand.NOTHING to OemInstruction(
            brand = OemBrand.NOTHING,
            subtitle = "Nothing OS",
            steps = listOf(
                OemStep(
                    text = "Settings → Battery → Battery optimization → StudyMetrics → Don't optimize.",
                    fallbackIntentAction = "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"
                ),
                OemStep(
                    text = "Settings → Apps → StudyMetrics → Battery → Unrestricted.",
                    fallbackIntentAction = "android.settings.APPLICATION_DETAILS_SETTINGS"
                )
            )
        ),

        OemBrand.PIXEL to OemInstruction(
            brand = OemBrand.PIXEL,
            subtitle = "Stock Android",
            steps = listOf(
                OemStep(
                    text = "Settings → Battery → Battery optimization → StudyMetrics → Don't optimize.",
                    fallbackIntentAction = "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"
                ),
                OemStep(
                    text = "Settings → Battery → Adaptive preferences — consider disabling Adaptive " +
                           "Battery if the daily 08:00 reminder ever feels delayed.",
                    fallbackIntentAction = "android.settings.BATTERY_SAVER_SETTINGS"
                )
            )
        ),

        OemBrand.TECNO to OemInstruction(
            brand = OemBrand.TECNO,
            subtitle = "HiOS / XOS (Tecno / Infinix)",
            steps = listOf(
                OemStep(
                    text = "Settings → Battery → Battery saver mode → Whitelist → add StudyMetrics.",
                    fallbackIntentAction = "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"
                ),
                OemStep(
                    text = "Settings → Apps → StudyMetrics → Auto-start → enable.",
                    intentTarget = OemIntentTarget(
                        "com.transsion.phonemanager",
                        "com.itel.autobootmanager.activity.AutoBootMgrActivity"
                    ),
                    fallbackIntentAction = "android.settings.APPLICATION_DETAILS_SETTINGS"
                )
            )
        ),

        OemBrand.UNKNOWN to OemInstruction(
            brand = OemBrand.UNKNOWN,
            subtitle = "Generic Android",
            steps = listOf(
                OemStep(
                    text = "Settings → Battery → Battery optimization → StudyMetrics → Don't optimize. " +
                           "(Path may vary on your device — search Settings for 'battery optimization' " +
                           "if the menu name differs.)",
                    fallbackIntentAction = "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"
                ),
                OemStep(
                    text = "Settings → Apps → StudyMetrics → Battery → Unrestricted (if available).",
                    fallbackIntentAction = "android.settings.APPLICATION_DETAILS_SETTINGS"
                ),
                OemStep(
                    text = "If your phone has an 'auto-start manager' or 'autostart permission' screen " +
                           "(common on Chinese OEMs), enable StudyMetrics there too.",
                    intentTarget = null
                )
            )
        )
    )
}
