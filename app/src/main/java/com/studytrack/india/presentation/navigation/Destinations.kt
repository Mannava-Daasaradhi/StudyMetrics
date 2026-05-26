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
    object SlotEdit            : Destinations("slot_edit/{subjectId}?slotId={slotId}") {
        fun build(subjectId: Long, slotId: Long?) =
            if (slotId == null) "slot_edit/$subjectId?slotId=-1" else "slot_edit/$subjectId?slotId=$slotId"
    }
    object PostingList         : Destinations("posting_list/{subjectId}") {
        fun build(subjectId: Long) = "posting_list/$subjectId"
    }
    object PostingEdit         : Destinations("posting_edit/{subjectId}?postingId={postingId}") {
        fun build(subjectId: Long, postingId: Long?) =
            if (postingId == null) "posting_edit/$subjectId?postingId=-1"
            else "posting_edit/$subjectId?postingId=$postingId"
    }
    object AttendanceSummary   : Destinations("attendance_summary")
    object AttendanceDetail    : Destinations("attendance_detail/{subjectId}") {
        fun build(subjectId: Long): String = "attendance_detail/$subjectId"
    }
    object AttendanceRecordEdit : Destinations("attendance_record_edit?subjectId={subjectId}&recordId={recordId}") {
        fun build(subjectId: Long?, recordId: Long?): String =
            "attendance_record_edit?subjectId=${subjectId ?: -1L}&recordId=${recordId ?: -1L}"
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
