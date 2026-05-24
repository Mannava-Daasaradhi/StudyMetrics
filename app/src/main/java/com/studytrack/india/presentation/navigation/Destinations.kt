package com.studytrack.india.presentation.navigation

sealed class Destinations(val route: String) {
    object Placeholder         : Destinations("placeholder")
    object ProfileSelection    : Destinations("profile_selection")
    object Home                : Destinations("home")
    object Settings            : Destinations("settings")
    object DevMenu             : Destinations("dev_menu")
    object PeriodList          : Destinations("period_list")
    object PeriodEdit          : Destinations("period_edit?periodId={periodId}") {
        fun build(periodId: Long?) = "period_edit?periodId=${periodId ?: -1L}"
    }
    object HolidayList         : Destinations("holiday_list")
    object HolidayEdit         : Destinations("holiday_edit?holidayId={holidayId}") {
        fun build(holidayId: Long?) = "holiday_edit?holidayId=${holidayId ?: -1L}"
    }
    object SubjectList         : Destinations("subject_list")
    object SubjectEdit         : Destinations("subject_edit?subjectId={subjectId}") {
        fun build(subjectId: Long?) = "subject_edit?subjectId=${subjectId ?: -1L}"
    }
    object SubjectDetail       : Destinations("subject_detail/{subjectId}") {
        fun build(subjectId: Long) = "subject_detail/$subjectId"
    }
    object SlotList            : Destinations("slot_list/{subjectId}") {
        fun build(subjectId: Long) = "slot_list/$subjectId"
    }
    object QrScan              : Destinations("qr_scan")
    object Logbook             : Destinations("logbook/{subjectId}") {
        fun build(subjectId: Long) = "logbook/$subjectId"
    }
    object StudyTimer          : Destinations("study_timer/{subjectId}") {
        fun build(subjectId: Long) = "study_timer/$subjectId"
    }
    object Export              : Destinations("export")
}
