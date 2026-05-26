package com.studytrack.india.domain.usecase.slot

import android.database.sqlite.SQLiteConstraintException
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.SessionType
import com.studytrack.india.domain.repository.ClassSlotRepository
import java.time.DayOfWeek
import java.time.LocalTime
import javax.inject.Inject

class UpdateSlotUseCase @Inject constructor(
    private val repo: ClassSlotRepository,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(
        id: Long,
        dayOfWeek: DayOfWeek,
        startTime: LocalTime,
        endTime: LocalTime,
        roomNumber: String?,
        sessionType: SessionType
    ): SlotSaveResult {
        val existing = repo.getById(id) ?: return SlotSaveResult.NotFound
        if (!startTime.isBefore(endTime)) return SlotSaveResult.InvalidTimeRange

        val safeRoom = roomNumber?.trim()?.takeIf { it.isNotEmpty() }
            ?.take(com.studytrack.india.domain.model.ClassSlot.MAX_ROOM_LENGTH)
        return try {
            repo.update(
                existing.copy(
                    dayOfWeek = dayOfWeek,
                    startTime = startTime,
                    endTime = endTime,
                    roomNumber = safeRoom,
                    sessionType = sessionType
                )
            )
            SlotSaveResult.Success(id)
        } catch (e: SQLiteConstraintException) {
            SlotSaveResult.DuplicateSlot
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "UpdateSlotUseCase")
            SlotSaveResult.Error(t.message ?: "Unknown")
        }
    }
}
