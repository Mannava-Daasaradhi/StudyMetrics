package com.studytrack.india.data.backup.dto

import com.studytrack.india.domain.model.Holiday
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Serializable
data class HolidayDto(
    val id: Long,
    val date: String,       // yyyy-MM-dd
    val name: String,
    val isCustom: Boolean,
    val state: String?
)

fun Holiday.toDto(): HolidayDto = HolidayDto(
    id = id,
    date = date.format(DateTimeFormatter.ISO_LOCAL_DATE),
    name = name,
    isCustom = isCustom,
    state = state
)

fun HolidayDto.toDomain(): Holiday = Holiday(
    id = id,
    date = LocalDate.parse(date),
    name = name,
    isCustom = isCustom,
    state = state
)
