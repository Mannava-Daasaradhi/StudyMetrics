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

val MIGRATION_4_5: Migration = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `class_slots` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `subjectId` INTEGER NOT NULL,
                `dayOfWeek` INTEGER NOT NULL,
                `startTime` TEXT NOT NULL,
                `endTime` TEXT NOT NULL,
                `roomNumber` TEXT,
                `sessionType` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL,
                FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_class_slots_subjectId` ON `class_slots` (`subjectId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_class_slots_dayOfWeek` ON `class_slots` (`dayOfWeek`)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_class_slots_subjectId_dayOfWeek_startTime` ON `class_slots` (`subjectId`, `dayOfWeek`, `startTime`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `clinical_postings` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `subjectId` INTEGER NOT NULL,
                `department` TEXT NOT NULL,
                `postingStartDate` TEXT NOT NULL,
                `postingEndDate` TEXT NOT NULL,
                `minHours` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL,
                FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_clinical_postings_subjectId` ON `clinical_postings` (`subjectId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_clinical_postings_postingStartDate` ON `clinical_postings` (`postingStartDate`)")
    }
}

val MIGRATION_6_7: Migration = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `geofence_locations` (
                `id` INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                `subjectId` INTEGER NOT NULL,
                `name` TEXT NOT NULL,
                `latitude` REAL NOT NULL,
                `longitude` REAL NOT NULL,
                `createdAt` INTEGER NOT NULL,
                FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_geofence_locations_subjectId` ON `geofence_locations` (`subjectId`)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_geofence_locations_subjectId_name` ON `geofence_locations` (`subjectId`, `name`)")
    }
}

val MIGRATION_7_8: Migration = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS subject_qr_codes (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                subjectId INTEGER NOT NULL,
                code TEXT NOT NULL,
                rotatedAt INTEGER NOT NULL,
                createdAt INTEGER NOT NULL,
                FOREIGN KEY (subjectId)
                    REFERENCES subjects(id)
                    ON DELETE CASCADE
                    ON UPDATE NO ACTION
            )
        """.trimIndent())
        db.execSQL("""
            CREATE UNIQUE INDEX IF NOT EXISTS index_subject_qr_codes_subjectId
            ON subject_qr_codes (subjectId)
        """.trimIndent())
    }
}

val MIGRATION_8_9: Migration = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `logbook_entries` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `subjectId` INTEGER NOT NULL,
                `date` TEXT NOT NULL,
                `logEntryType` TEXT NOT NULL,
                `caseType` TEXT NOT NULL,
                `patientInitials` TEXT NOT NULL,
                `diagnosis` TEXT NOT NULL,
                `procedureName` TEXT NOT NULL,
                `caseNotes` TEXT NOT NULL,
                `facultyName` TEXT NOT NULL,
                `photoUri` TEXT,
                `createdAt` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_logbook_entries_subjectId` " +
                    "ON `logbook_entries` (`subjectId`)"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_logbook_entries_subjectId_date` " +
                    "ON `logbook_entries` (`subjectId`, `date`)"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_logbook_entries_date` " +
                    "ON `logbook_entries` (`date`)"
        )
    }
}

val MIGRATION_9_10: Migration = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `study_sessions` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `subjectId` INTEGER,
                `startTimeMs` INTEGER NOT NULL,
                `endTimeMs` INTEGER,
                `pauseAccumulatedMs` INTEGER NOT NULL,
                `notes` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_subjectId` ON `study_sessions` (`subjectId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_startTimeMs` ON `study_sessions` (`startTimeMs`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_endTimeMs` ON `study_sessions` (`endTimeMs`)")
    }
}

val MIGRATION_5_6: Migration = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `attendance_records` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `subjectId` INTEGER NOT NULL,
                `date` TEXT NOT NULL,
                `slotId` INTEGER,
                `postingId` INTEGER,
                `status` TEXT NOT NULL,
                `hoursAttended` INTEGER,
                `markedAt` INTEGER NOT NULL,
                `markedSource` TEXT NOT NULL,
                `notes` TEXT,
                `createdAt` INTEGER NOT NULL,
                FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`slotId`) REFERENCES `class_slots`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL,
                FOREIGN KEY(`postingId`) REFERENCES `clinical_postings`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_attendance_records_subjectId` ON `attendance_records` (`subjectId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_attendance_records_date` ON `attendance_records` (`date`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_attendance_records_slotId` ON `attendance_records` (`slotId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_attendance_records_postingId` ON `attendance_records` (`postingId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_attendance_records_subjectId_date` ON `attendance_records` (`subjectId`, `date`)")
    }
}

val MIGRATION_10_11: Migration = object : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE `app_settings` ADD COLUMN " +
            "`attendancePromptEnabled` INTEGER NOT NULL DEFAULT 1"
        )
    }
}

/**
 * Make `geofence_locations.subjectId` nullable so a single campus-wide geofence
 * (subjectId IS NULL) can resolve the current class from the timetable on entry.
 * SQLite can't relax NOT NULL via ALTER, so recreate the table and copy rows.
 */
val MIGRATION_11_12: Migration = object : Migration(11, 12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `geofence_locations_new` (
                `id` INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                `subjectId` INTEGER,
                `name` TEXT NOT NULL,
                `latitude` REAL NOT NULL,
                `longitude` REAL NOT NULL,
                `createdAt` INTEGER NOT NULL,
                FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO `geofence_locations_new` (`id`, `subjectId`, `name`, `latitude`, `longitude`, `createdAt`)
            SELECT `id`, `subjectId`, `name`, `latitude`, `longitude`, `createdAt` FROM `geofence_locations`
            """.trimIndent()
        )
        db.execSQL("DROP TABLE `geofence_locations`")
        db.execSQL("ALTER TABLE `geofence_locations_new` RENAME TO `geofence_locations`")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_geofence_locations_subjectId` ON `geofence_locations` (`subjectId`)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_geofence_locations_subjectId_name` ON `geofence_locations` (`subjectId`, `name`)")
    }
}

/**
 * Mid-year opening balance: add `priorHeld` / `priorAttended` to `subjects` so a
 * student joining the app half-way through a term can seed their existing
 * attendance figures. Additive columns, default 0 — existing rows are untouched.
 */
val MIGRATION_12_13: Migration = object : Migration(12, 13) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `subjects` ADD COLUMN `priorHeld` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `subjects` ADD COLUMN `priorAttended` INTEGER NOT NULL DEFAULT 0")
    }
}
