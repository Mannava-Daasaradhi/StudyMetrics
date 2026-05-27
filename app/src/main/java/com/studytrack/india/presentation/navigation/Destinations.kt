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
        const val ARG_SUBJECT_ID = "subjectId"
        const val ROUTE = "subject_detail/{subjectId}"
        fun build(subjectId: Long) = "subject_detail/$subjectId"
        fun route(subjectId: Long) = "subject_detail/$subjectId"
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
    object QrScanner           : Destinations("qr_scanner") {
        fun route() = "qr_scanner"
    }
    object QrManager           : Destinations("qr_manager") {
        fun route() = "qr_manager"
    }
    object QrView              : Destinations("qr_view/{subjectId}") {
        fun route(subjectId: Long) = "qr_view/$subjectId"
        const val ARG_SUBJECT_ID = "subjectId"
    }
    object Logbook             : Destinations("logbook/{subjectId}") {
        fun build(subjectId: Long) = "logbook/$subjectId"
    }
    object StudyTimer          : Destinations("study_timer/{subjectId}") {
        fun build(subjectId: Long) = "study_timer/$subjectId"
    }
    object Export              : Destinations("export")
    object GeofenceList        : Destinations("geofence_list/{subjectId}") {
        const val ARG_SUBJECT_ID = "subjectId"
        fun build(subjectId: Long): String = "geofence_list/$subjectId"
    }
    object GeofenceEdit        : Destinations("geofence_edit/{subjectId}?geofenceId={geofenceId}") {
        const val ARG_SUBJECT_ID = "subjectId"
        const val ARG_GEOFENCE_ID = "geofenceId"
        fun build(subjectId: Long, geofenceId: Long? = null): String {
            val gid = geofenceId ?: 0L
            return "geofence_edit/$subjectId?geofenceId=$gid"
        }
    }
    object QuickMark           : Destinations("quick_mark/{slotId}/{date}") {
        const val ARG_SLOT_ID = "slotId"
        const val ARG_DATE = "date"

        fun route(slotId: Long, date: java.time.LocalDate) =
            "quick_mark/$slotId/$date"
    }

    // Module 12 — Logbook routes (plain objects; not sealed subclasses)
    object LogbookList {
        const val ARG_SUBJECT_ID = "subjectId"
        const val ROUTE = "logbook_list?subjectId={subjectId}"
        fun route(subjectId: Long = -1L): String = "logbook_list?subjectId=$subjectId"
    }

    object LogbookEdit {
        const val ARG_SUBJECT_ID = "subjectId"
        const val ARG_ENTRY_ID = "entryId"
        const val ROUTE = "logbook_edit/{subjectId}?entryId={entryId}"
        fun route(subjectId: Long, entryId: Long? = null): String {
            val base = "logbook_edit/$subjectId"
            return if (entryId == null) base else "$base?entryId=$entryId"
        }
    }

    object LogbookDetail {
        const val ARG_ENTRY_ID = "entryId"
        const val ROUTE = "logbook_detail/{entryId}"
        fun route(entryId: Long): String = "logbook_detail/$entryId"
    }

    object LogbookPhotoViewer {
        const val ARG_PATH = "path"
        const val ROUTE = "logbook_photo_viewer?path={path}"
        fun route(absolutePath: String): String {
            val encoded = android.net.Uri.encode(absolutePath)
            return "logbook_photo_viewer?path=$encoded"
        }
    }

    // Module 13 — Study Session Timer routes
    object StudySession {
        const val ARG_SUBJECT_ID = "subjectId"
        const val ROUTE = "study_session?subjectId={subjectId}"
        fun route(subjectId: Long = -1L): String = "study_session?subjectId=$subjectId"
    }

    object StudyHistory {
        const val ROUTE = "study_history"
        fun route(): String = ROUTE
    }

    object StudySessionDetail {
        const val ARG_ID = "id"
        const val ROUTE = "study_session_detail/{id}"
        fun route(id: Long): String = "study_session_detail/$id"
    }

    // Module 14 — Notifications settings sub-screen
    object NotificationsSettings {
        const val ROUTE = "notifications_settings"
        fun route(): String = ROUTE
    }

    // Module 15 — Battery walkthrough
    object BatteryWalkthrough {
        const val ROUTE = "battery_walkthrough"
        fun route(): String = ROUTE
    }

    // Module 17 — Backup / Restore
    object BackupRestore {
        const val ROUTE = "backup_restore"
        fun route(): String = ROUTE
    }

    object CreateBackup {
        const val ROUTE = "backup_create"
        fun route(): String = ROUTE
    }

    object RestoreFlow {
        const val ROUTE = "backup_restore_flow"
        fun route(): String = ROUTE
    }
}
