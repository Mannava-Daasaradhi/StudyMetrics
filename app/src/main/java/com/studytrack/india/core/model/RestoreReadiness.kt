package com.studytrack.india.core.model

import java.time.ZonedDateTime

data class RestoreReadiness(
    val manifest: BackupManifest,
    val generatedAtZdt: ZonedDateTime
)
