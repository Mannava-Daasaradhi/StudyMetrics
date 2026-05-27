package com.studytrack.india.domain.model

data class AttendanceCsvRow(
    val date: String,
    val subjectCode: String,
    val subjectName: String,
    val slotDay: String,
    val slotStart: String,
    val slotEnd: String,
    val postingDept: String,
    val status: String,
    val markedSource: String,
    val hoursAttended: String,
    val notes: String
) {
    fun toArray(): Array<String> = arrayOf(
        date, subjectCode, subjectName,
        slotDay, slotStart, slotEnd,
        postingDept, status, markedSource, hoursAttended, notes
    )
    companion object {
        val HEADERS: Array<String> = arrayOf(
            "date", "subject_code", "subject_name",
            "slot_day", "slot_start", "slot_end",
            "posting_dept", "status", "marked_source",
            "hours_attended", "notes"
        )
    }
}
