package com.studytrack.india.core.model

enum class MarkedSource(val displayName: String) {
    MANUAL("Manual"),
    QR("QR scan"),
    GEOFENCE("Geofence"),
    AUTO_PROMPT("Auto-prompt"),
    BACKFILLED("Backfilled")
}
