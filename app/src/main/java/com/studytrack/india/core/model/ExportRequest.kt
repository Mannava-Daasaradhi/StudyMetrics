package com.studytrack.india.core.model

import java.time.LocalDate

data class ExportRequest(
    val type: ExportType,
    val start: LocalDate? = null,
    val end: LocalDate? = null
)
