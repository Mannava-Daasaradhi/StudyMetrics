package com.studytrack.india.core.model

import java.time.ZonedDateTime

data class ExportFile(
    val absolutePath: String,
    val fileName: String,
    val sizeBytes: Long,
    val modifiedAt: ZonedDateTime,
    val exportType: ExportType?
)
