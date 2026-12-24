package community.flock.eco.workday.application.leaveday.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPageOf
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayPerson
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort
import community.flock.eco.workday.application.leaveday.domain.ports.PersonPort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.model.LeaveDay as LeaveDayEntity

// A leave day refers to its person by id only: the persons come from the person slice, through the
// person port of the leaveday slice, loaded in one go for a list of leave days.
@Component
@Transactional
class LeaveDayPersistenceAdapter(
    private val leaveDayRepository: LeaveDayRepository,
    private val personPort: PersonPort,
    private val entityManager: EntityManager,
) : LeaveDayPersistencePort {
    override fun findByCode(code: String): LeaveDay? =
        leaveDayRepository
            .findByCode(code)
            .toNullable()
            ?.let { listOf(it).toDomain().single() }

    override fun findByCodeForUpdate(code: String): LeaveDay? =
        leaveDayRepository
            .findByCode(code)
            .toNullable()
            ?.let(entityManager::locked)
            ?.let { listOf(it).toDomain().single() }

    override fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<LeaveDay> = findAllByPerson(personPort.findByUuid(personUuid), pageable)

    override fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<LeaveDay> = findAllByPerson(personPort.findByUserCode(userCode), pageable)

    private fun findAllByPerson(
        person: LeaveDayPerson?,
        pageable: Pageable,
    ): Page<LeaveDay> =
        if (person == null) {
            Page(totalPages = 0, totalElements = 0, content = emptyList())
        } else {
            leaveDayRepository
                .findAllByPersonId(person.internalId, pageable.toEntity())
                .toDomainPageOf { it.toDomain(person) }
        }

    override fun findAllByStatus(status: ApprovalStatus): List<LeaveDay> =
        leaveDayRepository
            .findAllByStatus(status.toEntity())
            .toDomain()

    override fun findAllByStatusInAndType(
        statuses: Collection<ApprovalStatus>,
        type: LeaveDayType,
    ): List<LeaveDay> =
        leaveDayRepository
            .findAllByStatusInAndType(statuses.map { it.toEntity() }, type.toEntity())
            .toDomain()

    // The query fetches the days along, which repeats a leave day for each of them
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<LeaveDay> =
        leaveDayRepository
            .findAllActive(from, to)
            .toSet()
            .toDomain()

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<LeaveDay> {
        val person = personPort.findByUuid(personUuid) ?: return emptyList()
        return leaveDayRepository
            .findAllActiveByPerson(from, to, person.internalId)
            .toSet()
            .toDomain(person)
    }

    override fun save(leaveDay: LeaveDay): LeaveDay =
        leaveDayRepository
            .save(leaveDay.toEntity())
            .toDomain(leaveDay.person)

    override fun deleteByCode(code: String) = leaveDayRepository.deleteByCode(code)

    /**
     * The domain leave days of [this] entities, with their persons loaded in one go. When all of
     * them are of one [person] that is known already, the persons are not loaded.
     */
    private fun Iterable<LeaveDayEntity>.toDomain(person: LeaveDayPerson? = null): List<LeaveDay> {
        val entities = toList()
        val persons =
            person?.let { mapOf(it.internalId to it) }
                ?: personPort.findAllByInternalIds(entities.map { it.personId }.toSet()).associateBy { it.internalId }
        return entities.map { it.toDomain(persons.getValue(it.personId)) }
    }
}
