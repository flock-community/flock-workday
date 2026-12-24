package community.flock.eco.workday.application.workday.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPageOf
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.workday.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.workday.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.model.WorkDayAssignment
import community.flock.eco.workday.application.workday.domain.ports.AssignmentPort
import community.flock.eco.workday.application.workday.domain.ports.WorkDayPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.workday.adapters.outbound.database.model.WorkDay as WorkDayEntity

// A work day refers to its assignment by id only: the assignments come from the assignment slice,
// through the assignment port of the workday slice, loaded in one go for a list of work days. The
// work days of a person are the work days on the assignments of that person.
@Component
@Transactional
class WorkDayPersistenceAdapter(
    private val workDayRepository: WorkDayRepository,
    private val assignmentPort: AssignmentPort,
    private val entityManager: EntityManager,
) : WorkDayPersistencePort {
    override fun findByCode(code: String): WorkDay? =
        workDayRepository
            .findByCode(code)
            .toNullable()
            ?.let { listOf(it).toDomain().single() }

    override fun findByCodeForUpdate(code: String): WorkDay? =
        workDayRepository
            .findByCode(code)
            .toNullable()
            ?.let(entityManager::locked)
            ?.let { listOf(it).toDomain().single() }

    override fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<WorkDay> = findAllByAssignments(assignmentPort.findAllByPersonUuid(personUuid), pageable)

    override fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<WorkDay> = findAllByAssignments(assignmentPort.findAllByPersonUserCode(userCode), pageable)

    private fun findAllByAssignments(
        assignments: List<WorkDayAssignment>,
        pageable: Pageable,
    ): Page<WorkDay> {
        if (assignments.isEmpty()) return Page(totalPages = 0, totalElements = 0, content = emptyList())
        val known = assignments.associateBy { it.internalId }
        return workDayRepository
            .findAllByAssignmentIdIn(known.keys, pageable.toEntity())
            .toDomainPageOf { it.toDomain(known) }
    }

    override fun findAllByStatus(status: ApprovalStatus): List<WorkDay> =
        workDayRepository
            .findAllByStatus(status.toEntity())
            .toDomain()

    // The query fetches the days along, which repeats a work day for each of them
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<WorkDay> =
        workDayRepository
            .findAllActive(from, to)
            .toSet()
            .toDomain()

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<WorkDay> {
        val known = assignmentPort.findAllByPersonUuid(personUuid).associateBy { it.internalId }
        if (known.isEmpty()) return emptyList()
        return workDayRepository
            .findAllActiveByAssignments(from, to, known.keys)
            .toSet()
            .toDomain(known)
    }

    override fun getTotalHoursByAssignmentId(assignmentId: Long): Int = workDayRepository.getTotalHoursByAssignmentId(assignmentId)

    override fun save(workDay: WorkDay): WorkDay =
        workDayRepository
            .save(workDay.toEntity())
            .toDomain(workDay.assignment)

    override fun deleteByCode(code: String) = workDayRepository.deleteByCode(code)

    /**
     * The domain work days of [this] entities, with their assignments loaded in one go. The [known]
     * assignments, by internal id, are not loaded again.
     */
    private fun Iterable<WorkDayEntity>.toDomain(known: Map<Long, WorkDayAssignment> = emptyMap()): List<WorkDay> {
        val entities = toList()
        val missing = entities.map { it.assignmentId }.toSet() - known.keys
        val assignments = known + assignmentPort.findAllByInternalIds(missing).associateBy { it.internalId }
        return entities.map { it.toDomain(assignments.getValue(it.assignmentId)) }
    }
}
