package com.studytrack.india.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.core.model.MarkedSource
import java.time.LocalDate

@Entity(
    tableName = "attendance_records",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ClassSlotEntity::class,
            parentColumns = ["id"],
            childColumns = ["slotId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = ClinicalPostingEntity::class,
            parentColumns = ["id"],
            childColumns = ["postingId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["subjectId"]),
        Index(value = ["date"]),
        Index(value = ["slotId"]),
        Index(value = ["postingId"]),
        Index(value = ["subjectId", "date"])
    ]
)
data class AttendanceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val date: LocalDate,
    val slotId: Long?,
    val postingId: Long?,
    val status: AttendanceStatus,
    val hoursAttended: Int?,
    val markedAt: Long,
    val markedSource: MarkedSource,
    val notes: String?,
    val createdAt: Long
)
