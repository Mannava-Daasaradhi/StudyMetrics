package com.studytrack.india.data.repository

import com.studytrack.india.data.local.dao.SubjectDao
import com.studytrack.india.data.local.entity.SubjectEntity
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.repository.SubjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubjectRepositoryImpl @Inject constructor(
    private val dao: SubjectDao
) : SubjectRepository {

    override fun observeByPeriod(periodId: Long): Flow<List<Subject>> =
        dao.observeByPeriod(periodId).map { list -> list.map { it.toDomain() } }

    override fun observeAll(): Flow<List<Subject>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeById(id: Long): Flow<Subject?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun getById(id: Long): Subject? = dao.getById(id)?.toDomain()

    override suspend fun create(subject: Subject): Long =
        dao.insert(subject.toEntity(forceNewId = true))

    override suspend fun update(subject: Subject) = dao.update(subject.toEntity(forceNewId = false))

    override suspend fun deleteById(id: Long): Int = dao.deleteById(id)

    override suspend fun deleteByPeriod(periodId: Long): Int = dao.deleteByPeriod(periodId)

    override fun observeCountByPeriod(periodId: Long): Flow<Int> =
        dao.observeCountByPeriod(periodId)

    override suspend fun deleteAll() = dao.deleteAll()

    override suspend fun replaceAll(items: List<Subject>) {
        dao.deleteAll()
        dao.insertAll(items.map { it.toEntity(forceNewId = false) })
    }

    private fun SubjectEntity.toDomain(): Subject = Subject(
        id = id,
        academicPeriodId = academicPeriodId,
        name = name,
        code = code,
        subjectType = subjectType,
        classType = classType,
        credits = credits,
        subjectColor = subjectColor,
        teacherName = teacherName,
        department = department,
        minPostingHours = minPostingHours,
        internalAssessmentDate1 = internalAssessmentDate1,
        internalAssessmentDate2 = internalAssessmentDate2,
        createdAt = createdAt,
        priorHeld = priorHeld,
        priorAttended = priorAttended
    )

    private fun Subject.toEntity(forceNewId: Boolean): SubjectEntity = SubjectEntity(
        id = if (forceNewId) 0L else id,
        academicPeriodId = academicPeriodId,
        name = name,
        code = code,
        subjectType = subjectType,
        classType = classType,
        credits = credits,
        subjectColor = subjectColor,
        teacherName = teacherName,
        department = department,
        minPostingHours = minPostingHours,
        internalAssessmentDate1 = internalAssessmentDate1,
        internalAssessmentDate2 = internalAssessmentDate2,
        createdAt = createdAt,
        priorHeld = priorHeld,
        priorAttended = priorAttended
    )
}
