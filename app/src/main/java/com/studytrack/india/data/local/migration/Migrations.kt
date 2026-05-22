package com.studytrack.india.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * v1 -> v2: adds academic_periods table.
 *
 * The DDL below MUST match what Room generates for AcademicPeriodEntity. If a future
 * Room version changes its DDL format and schema validation fails on startup, copy
 * the createSql from app/schemas/com.studytrack.india.data.local.AppDatabase/2.json
 * verbatim into this migration.
 */
val MIGRATION_1_2: Migration = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `academic_periods` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `startDate` TEXT NOT NULL,
                `endDate` TEXT NOT NULL,
                `profileType` TEXT NOT NULL,
                `mbbsPhase` TEXT,
                `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}
