package com.studytrack.india.data.repository

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.data.local.dao.StudySessionDao
import com.studytrack.india.data.local.entity.StudySessionEntity
import com.studytrack.india.domain.model.StudySession
import com.studytrack.india.domain.repository.StudySessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudySessionRepositoryImpl @Inject constructor(
    private val dao: StudySessionDao,
    private val crashReporter: CrashReporter
) : StudySessionRepository {

    override suspend fun getById(id: Long): StudySession? =
        runCatchingDb("getById id=$id") { dao.getById(id)?.toDomain() }

    override fun observeById(id: Long): Flow<StudySession?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun getActive(): StudySession? =
        runCatchingDb("getActive") { dao.getActive()?.toDomain() }

    override fun observeActive(): Flow<StudySession?> =
        dao.observeActive().map { it?.toDomain() }

    override fun observeInRange(fromMs: Long, toMs: Long): Flow<List<StudySession>> =
        dao.observeInRange(fromMs, toMs).map { list -> list.map { it.toDomain() } }

    override fun observeBySubject(subjectId: Long?): Flow<List<StudySession>> =
        dao.observeBySubject(subjectId).map { list -> list.map { it.toDomain() } }

    override fun observeActiveMillisInRange(fromMs: Long, toMs: Long): Flow<Long> =
        dao.observeActiveMillisInRange(fromMs, toMs)

    override fun observeActiveMillisForSubject(subjectId: Long): Flow<Long> =
        dao.observeActiveMillisForSubject(subjectId)

    override suspend fun insert(session: StudySession): Long =
        runCatchingDb("insert subjectId=${session.subjectId}") {
            dao.insert(session.toEntity())
        } ?: -1L

    override suspend fun update(session: StudySession) {
        runCatchingDb("update id=${session.id}") { dao.update(session.toEntity()) }
    }

    override suspend fun deleteById(id: Long): Int =
        runCatchingDb("deleteById id=$id") { dao.deleteById(id) } ?: 0

    override suspend fun deleteAll() {
        runCatchingDb("deleteAll") { dao.deleteAll() }
    }

    override fun observeAll(): Flow<List<StudySession>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun replaceAll(items: List<StudySession>) {
        runCatchingDb("replaceAll") {
            dao.deleteAll()
            dao.insertAll(items.map { it.toEntity() })
        }
    }

    private suspend fun <T> runCatchingDb(context: String, block: suspend () -> T): T? {
        return try { block() } catch (t: Throwable) {
            crashReporter.recordCrash(t, "StudySessionRepository.$context")
            null
        }
    }
}

private fun StudySessionEntity.toDomain(): StudySession = StudySession(
    id, subjectId, startTimeMs, endTimeMs, pauseAccumulatedMs,
    notes, createdAt, updatedAt
)

private fun StudySession.toEntity(): StudySessionEntity = StudySessionEntity(
    id, subjectId, startTimeMs, endTimeMs, pauseAccumulatedMs,
    notes, createdAt, updatedAt
)
