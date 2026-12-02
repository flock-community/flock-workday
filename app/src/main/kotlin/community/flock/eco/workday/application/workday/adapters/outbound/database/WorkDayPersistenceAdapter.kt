package community.flock.eco.workday.application.workday.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.workday.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.workday.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.ports.WorkDayPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.Assignment as AssignmentEntity

@Component
@Transactional
class WorkDayPersistenceAdapter(
    private val workDayRepository: WorkDayRepository,
    private val entityManager: EntityManager,
) : WorkDayPersistencePort {
    override fun findByCode(code: String): WorkDay? =
        workDayRepository
            .findByCode(code)
            .toNullable()
            ?.toDomain()

    override fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<WorkDay> =
        workDayRepository
            .findAllByAssignmentPersonUuid(personUuid, pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<WorkDay> =
        workDayRepository
            .findAllByAssignmentPersonUserCode(userCode, pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllByStatus(status: ApprovalStatus): List<WorkDay> =
        workDayRepository
            .findAllByStatus(status.toEntity())
            .map { it.toDomain() }

    // The query fetches the days along, which repeats a work day for each of them
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<WorkDay> =
        workDayRepository
            .findAllActive(from, to)
            .toSet()
            .map { it.toDomain() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<WorkDay> =
        workDayRepository
            .findAllActiveByPerson(from, to, personUuid)
            .toSet()
            .map { it.toDomain() }

    override fun getTotalHoursByAssignmentId(assignmentId: Long): Int =
        workDayRepository.getTotalHoursByAssignment(entityManager.getReference(AssignmentEntity::class.java, assignmentId))

    override fun save(workDay: WorkDay): WorkDay {
        val assignment = entityManager.getReference(AssignmentEntity::class.java, workDay.assignment.internalId)
        return workDayRepository
            .save(workDay.toEntity(assignment))
            .toDomain()
    }

    override fun deleteByCode(code: String) = workDayRepository.deleteByCode(code)
}
