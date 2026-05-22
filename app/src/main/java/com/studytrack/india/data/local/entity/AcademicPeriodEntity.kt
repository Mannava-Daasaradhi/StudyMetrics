package com.studytrack.india.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.studytrack.india.core.model.MbbsPhase
import com.studytrack.india.core.model.StudentProfile
import java.time.LocalDate

@Entity(tableName = "academic_periods")
data class AcademicPeriodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val profileType: StudentProfile,
    val mbbsPhase: MbbsPhase?,
    val createdAt: Long
)
