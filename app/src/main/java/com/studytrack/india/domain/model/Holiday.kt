package com.studytrack.india.domain.model

import java.time.LocalDate

data class Holiday(
    val id: Long,
    val date: LocalDate,
    val name: String,
    val isCustom: Boolean,
    val state: String?
) {
    companion object {
        const val MAX_NAME_LENGTH: Int = 80
        const val MAX_STATE_LENGTH: Int = 50
    }
}
