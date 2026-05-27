package com.studytrack.india.domain.model

data class SubjectCsvRow(
    val code: String,
    val name: String,
    val subjectType: String,
    val medicalClassType: String,
    val credits: String,
    val teacherName: String,
    val department: String,
    val minPostingHours: String,
    val ia1Date: String,
    val ia2Date: String
) {
    fun toArray(): Array<String> = arrayOf(
        code, name, subjectType, medicalClassType, credits,
        teacherName, department, minPostingHours, ia1Date, ia2Date
    )
    companion object {
        val HEADERS: Array<String> = arrayOf(
            "code", "name", "subject_type", "medical_class_type", "credits",
            "teacher_name", "department", "min_posting_hours",
            "ia1_date", "ia2_date"
        )
    }
}
