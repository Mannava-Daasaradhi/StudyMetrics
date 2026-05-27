package com.studytrack.india.data.local

import androidx.room.TypeConverter
import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.core.model.CaseType
import com.studytrack.india.core.model.LogEntryType
import com.studytrack.india.core.model.MarkedSource
import com.studytrack.india.core.model.MbbsPhase
import com.studytrack.india.core.model.MedicalClassType
import com.studytrack.india.core.model.SessionType
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.model.SubjectType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class CommonTypeConverters {
    private val dateFmt: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val timeFmt: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_TIME
    private val dateTimeFmt: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    @TypeConverter fun localDateToString(d: LocalDate?): String? = d?.format(dateFmt)
    @TypeConverter fun stringToLocalDate(s: String?): LocalDate? = s?.let { LocalDate.parse(it, dateFmt) }

    @TypeConverter fun localTimeToString(t: LocalTime?): String? = t?.format(timeFmt)
    @TypeConverter fun stringToLocalTime(s: String?): LocalTime? = s?.let { LocalTime.parse(it, timeFmt) }

    @TypeConverter fun localDateTimeToString(dt: LocalDateTime?): String? = dt?.format(dateTimeFmt)
    @TypeConverter fun stringToLocalDateTime(s: String?): LocalDateTime? = s?.let { LocalDateTime.parse(it, dateTimeFmt) }

    @TypeConverter fun dayOfWeekToInt(d: DayOfWeek?): Int? = d?.value
    @TypeConverter fun intToDayOfWeek(i: Int?): DayOfWeek? = i?.let { DayOfWeek.of(it) }

    @TypeConverter fun studentProfileToString(p: StudentProfile?): String? = p?.name
    @TypeConverter fun stringToStudentProfile(s: String?): StudentProfile? = s?.let { StudentProfile.valueOf(it) }

    @TypeConverter fun mbbsPhaseToString(p: MbbsPhase?): String? = p?.name
    @TypeConverter fun stringToMbbsPhase(s: String?): MbbsPhase? = s?.let { MbbsPhase.valueOf(it) }

    @TypeConverter fun subjectTypeToString(p: SubjectType?): String? = p?.name
    @TypeConverter fun stringToSubjectType(s: String?): SubjectType? = s?.let { SubjectType.valueOf(it) }

    @TypeConverter fun medicalClassTypeToString(p: MedicalClassType?): String? = p?.name
    @TypeConverter fun stringToMedicalClassType(s: String?): MedicalClassType? = s?.let { MedicalClassType.valueOf(it) }

    @TypeConverter fun sessionTypeToString(p: SessionType?): String? = p?.name
    @TypeConverter fun stringToSessionType(s: String?): SessionType? = s?.let { SessionType.valueOf(it) }

    @TypeConverter fun attendanceStatusToString(p: AttendanceStatus?): String? = p?.name
    @TypeConverter fun stringToAttendanceStatus(s: String?): AttendanceStatus? = s?.let { AttendanceStatus.valueOf(it) }

    @TypeConverter fun markedSourceToString(p: MarkedSource?): String? = p?.name
    @TypeConverter fun stringToMarkedSource(s: String?): MarkedSource? = s?.let { MarkedSource.valueOf(it) }

    @TypeConverter fun caseTypeToString(value: CaseType?): String? = value?.name
    @TypeConverter fun stringToCaseType(value: String?): CaseType? = value?.let { CaseType.valueOf(it) }

    @TypeConverter fun logEntryTypeToString(value: LogEntryType?): String? = value?.name
    @TypeConverter fun stringToLogEntryType(value: String?): LogEntryType? = value?.let { LogEntryType.valueOf(it) }
}
