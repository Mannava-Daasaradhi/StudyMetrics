package com.studytrack.india.core.util

import android.os.Build
import com.studytrack.india.core.model.OemBrand

/**
 * Maps the current device's [Build.MANUFACTURER] + [Build.BRAND] to
 * an [OemBrand] from the supported catalog.
 *
 * Matching is case-insensitive substring. We check MANUFACTURER
 * first (more canonical) then BRAND (catches "Redmi" on a Xiaomi-
 * branded MANUFACTURER, "POCO" on Redmi-branded MANUFACTURER, etc.).
 */
object OemDetection {

    fun detect(): OemBrand {
        val mfr = (Build.MANUFACTURER ?: "").lowercase()
        val brand = (Build.BRAND ?: "").lowercase()
        return detectFrom(mfr, brand)
    }

    // Why: extracted so unit tests can exercise the matching logic without
    // needing a real Android Build environment.
    internal fun detectFrom(mfr: String, brand: String): OemBrand {
        val combined = "${mfr.lowercase()}|${brand.lowercase()}"

        return when {
            combined.contains("xiaomi") ||
                combined.contains("redmi") ||
                combined.contains("poco") -> OemBrand.XIAOMI
            combined.contains("samsung") -> OemBrand.SAMSUNG
            combined.contains("realme") -> OemBrand.REALME
            combined.contains("vivo") ||
                combined.contains("iqoo") -> OemBrand.VIVO
            combined.contains("oppo") -> OemBrand.OPPO
            combined.contains("oneplus") -> OemBrand.ONEPLUS
            combined.contains("motorola") ||
                combined.contains("moto") -> OemBrand.MOTOROLA
            combined.contains("nothing") -> OemBrand.NOTHING
            combined.contains("google") ||
                combined.contains("pixel") -> OemBrand.PIXEL
            combined.contains("tecno") ||
                combined.contains("infinix") -> OemBrand.TECNO
            else -> OemBrand.UNKNOWN
        }
    }
}
