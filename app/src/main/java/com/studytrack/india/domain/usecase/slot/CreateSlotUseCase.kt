package com.studytrack.india.domain.usecase.slot

import android.database.sqlite.SQLiteConstraintException
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.SessionType
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.SubjectRepository
import java.time.DayOfWeek
import java.time.LocalTime
import javax.inject.Inject

class CreateSlotUseCase @Inject constructor(
    private val slotRepo: ClassSlotRepository,
    private val subjectRepo: SubjectRepository,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(
        subjectId: Long,
        dayOfWeek: DayOfWeek,
        startTime: LocalTime,
        endTime: LocalTime,
        roomNumber: String?,
        sessionType: SessionType
    ): SlotSaveResult {
        subjectRepo.getById(subjectId) ?: return SlotSaveResult.SubjectNotFound
        if (!startTime.isBefore(endTime)) return SlotSaveResult.InvalidTimeRange

        val safeRoom = roomNumber?.trim()?.takeIf { it.isNotEmpty() }?.take(ClassSlot.MAX_ROOM_LENGTH)
        return try {
            val newId = slotRepo.create(
                ClassSlot(
                    id = 0L,
                    subjectId = subjectId,
                    dayOfWeek = dayOfWeek,
                    startTime = startTime,
                    endTime = endTime,
                    roomNumber = safeRoom,
                    sessionType = sessionType,
                    createdAt = clock.toEpochMillis(clock.currentDateTime())
                )
            )
            SlotSaveResult.Success(newId)
        } catch (e: SQLiteConstraintException) {
            SlotSaveResult.DuplicateSlot
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "CreateSlotUseCase")
            SlotSaveResult.Error(t.message ?: "Unknown")
        }
    }
}
