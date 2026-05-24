package com.studytrack.india.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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

val MIGRATION_2_3: Migration = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `holidays` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `date` INTEGER NOT NULL,
                `name` TEXT NOT NULL,
                `isCustom` INTEGER NOT NULL,
                `state` TEXT
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_holidays_date` ON `holidays` (`date`)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_holidays_date_name` ON `holidays` (`date`, `name`)")
    }
}

val MIGRATION_3_4: Migration = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `subjects` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `academicPeriodId` INTEGER NOT NULL,
                `name` TEXT NOT NULL,
                `code` TEXT NOT NULL,
                `subjectType` TEXT,
                `classType` TEXT,
                `credits` INTEGER NOT NULL,
                `subjectColor` INTEGER NOT NULL,
                `teacherName` TEXT,
                `department` TEXT,
                `minPostingHours` INTEGER,
                `internalAssessmentDate1` TEXT,
                `internalAssessmentDate2` TEXT,
                `createdAt` INTEGER NOT NULL,
                FOREIGN KEY(`academicPeriodId`) REFERENCES `academic_periods`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_subjects_academicPeriodId` ON `subjects` (`academicPeriodId`)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_subjects_academicPeriodId_code` ON `subjects` (`academicPeriodId`, `code`)")
    }
}
