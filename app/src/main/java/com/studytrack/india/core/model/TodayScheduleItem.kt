package com.studytrack.india.core.model

import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.model.Subject

/**
 * One row in HomeScreen.TodayScheduleSection. Pairs a slot with its
 * subject + already-marked attendance status (if any).
 */
data class TodayScheduleItem(
    val slot: ClassSlot,
    val subject: Subject,
    val markedStatus: AttendanceStatus?,
    val isHoliday: Boolean
) {
    val displayStatus: ScheduleSlotStatus = when {
        isHoliday -> ScheduleSlotStatus.HOLIDAY
        slot.sessionType == com.studytrack.india.core.model.SessionType.EMERGENCY ->
            ScheduleSlotStatus.EMERGENCY
        markedStatus == AttendanceStatus.PRESENT -> ScheduleSlotStatus.MARKED_PRESENT
        markedStatus == AttendanceStatus.ABSENT -> ScheduleSlotStatus.MARKED_ABSENT
        markedStatus == AttendanceStatus.ON_LEAVE -> ScheduleSlotStatus.ON_LEAVE
        markedStatus == AttendanceStatus.EXCUSED -> ScheduleSlotStatus.EXCUSED
        else -> ScheduleSlotStatus.PENDING
    }
}

enum class ScheduleSlotStatus(val label: String) {
    PENDING("Pending"),
    MARKED_PRESENT("Marked present"),
    MARKED_ABSENT("Marked absent"),
    ON_LEAVE("On leave"),
    EXCUSED("Excused"),
    HOLIDAY("Holiday"),
    EMERGENCY("Emergency")
}
