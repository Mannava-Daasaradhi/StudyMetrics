package com.studytrack.india.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.studytrack.india.core.model.MedicalClassType
import com.studytrack.india.core.model.SubjectType
import java.time.LocalDate

@Entity(
    tableName = "subjects",
    foreignKeys = [
        ForeignKey(
            entity = AcademicPeriodEntity::class,
            parentColumns = ["id"],
            childColumns = ["academicPeriodId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["academicPeriodId"]),
        Index(value = ["academicPeriodId", "code"], unique = true)
    ]
)
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val academicPeriodId: Long,
    val name: String,
    val code: String,
    val subjectType: SubjectType?,
    val classType: MedicalClassType?,
    val credits: Int,
    val subjectColor: Int,
    val teacherName: String?,
    val department: String?,
    val minPostingHours: Int?,
    val internalAssessmentDate1: LocalDate?,
    val internalAssessmentDate2: LocalDate?,
    val createdAt: Long
)
