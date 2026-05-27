package com.studytrack.india.core.model

/**
 * Phone manufacturers whose battery-optimisation behaviour we ship
 * dedicated instructions for. Detected via [com.studytrack.india.core
 * .util.OemDetection].
 *
 * "UNKNOWN" is the fallback bucket — every device that doesn't match
 * a known string sees the generic instruction card.
 */
enum class OemBrand(val displayName: String) {
    XIAOMI("Xiaomi / MIUI / Redmi / POCO"),
    SAMSUNG("Samsung (One UI)"),
    REALME("Realme (Realme UI)"),
    VIVO("Vivo / iQOO (FuntouchOS / OriginOS)"),
    OPPO("OPPO (ColorOS)"),
    ONEPLUS("OnePlus (OxygenOS)"),
    MOTOROLA("Motorola (My UX)"),
    NOTHING("Nothing OS"),
    PIXEL("Google Pixel"),
    TECNO("Tecno / Infinix"),
    UNKNOWN("Other Android")
}
