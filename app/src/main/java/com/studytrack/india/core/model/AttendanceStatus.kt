package com.studytrack.india.core.model

enum class AttendanceStatus(val displayName: String, val countsAsAttended: Boolean) {
    PRESENT("Present", true),
    ABSENT("Absent", false),
    ON_LEAVE("On leave", false),
    EXCUSED("Excused / Condoned", true)
}
