package com.studytrack.india.core.model

import kotlinx.serialization.Serializable

@Serializable
data class BackupManifest(
    val schemaVersion: Int,
    val dbVersion: Int,
    val appVersionName: String,
    val appVersionCode: Int,
    val generatedAtIso: String,
    val studentProfile: String,        // StudentProfile.name
    val counts: BackupCounts,
    val integrityHashHex: String
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}
