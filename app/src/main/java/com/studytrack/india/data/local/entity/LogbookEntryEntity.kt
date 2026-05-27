package com.studytrack.india.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.studytrack.india.core.model.CaseType
import com.studytrack.india.core.model.LogEntryType
import java.time.LocalDate

@Entity(
    tableName = "logbook_entries",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["subjectId"]),
        Index(value = ["subjectId", "date"]),
        Index(value = ["date"])
    ]
)
data class LogbookEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val date: LocalDate,
    val logEntryType: LogEntryType,
    val caseType: CaseType,
    val patientInitials: String,
    val diagnosis: String,
    val procedureName: String,
    val caseNotes: String,
    val facultyName: String,
    val photoUri: String?,
    val createdAt: Long,
    val updatedAt: Long
)
