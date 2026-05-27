package com.studytrack.india.data.repository

import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.data.local.dao.HolidayDao
import com.studytrack.india.data.local.entity.HolidayEntity
import com.studytrack.india.domain.model.Holiday
import com.studytrack.india.domain.repository.HolidayRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HolidayRepositoryImpl @Inject constructor(
    private val dao: HolidayDao,
    private val clock: IndianClock
) : HolidayRepository {

    override fun observeAll(): Flow<List<Holiday>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeInRange(startInclusive: LocalDate, endInclusive: LocalDate): Flow<List<Holiday>> {
        val startMillis = clock.toEpochMillis(startInclusive)
        val endMillis = clock.toEpochMillis(endInclusive)
        return dao.observeInRange(startMillis, endMillis).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getById(id: Long): Holiday? = dao.getById(id)?.toDomain()

    override suspend fun isHoliday(date: LocalDate): Boolean =
        dao.isHoliday(clock.toEpochMillis(date))

    override fun observeIsHoliday(date: LocalDate): Flow<Boolean> =
        dao.observeIsHoliday(clock.toEpochMillis(date))

    override suspend fun add(holiday: Holiday): Long = dao.insert(holiday.toEntity(forceNewId = true))

    override suspend fun addAll(holidays: List<Holiday>): List<Long> =
        dao.insertAll(holidays.map { it.toEntity(forceNewId = true) })

    override suspend fun update(holiday: Holiday) = dao.update(holiday.toEntity(forceNewId = false))

    override suspend fun deleteById(id: Long): Int = dao.deleteById(id)

    override suspend fun deleteAll() = dao.deleteAll()

    override suspend fun count(): Int = dao.count()

    override suspend fun replaceAll(items: List<Holiday>) {
        dao.deleteAll()
        dao.insertAll(items.map { it.toEntity(forceNewId = false) })
    }

    private fun HolidayEntity.toDomain(): Holiday = Holiday(
        id = id,
        date = clock.toLocalDate(date),
        name = name,
        isCustom = isCustom,
        state = state
    )

    private fun Holiday.toEntity(forceNewId: Boolean): HolidayEntity = HolidayEntity(
        id = if (forceNewId) 0L else id,
        date = clock.toEpochMillis(date),
        name = name,
        isCustom = isCustom,
        state = state
    )
}
