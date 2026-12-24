package community.flock.eco.workday.application.unassignedday.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPageOf
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.unassignedday.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.unassignedday.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDay
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDayPerson
import community.flock.eco.workday.application.unassignedday.domain.ports.PersonPort
import community.flock.eco.workday.application.unassignedday.domain.ports.UnassignedDayPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.unassignedday.adapters.outbound.database.model.UnassignedDay as UnassignedDayEntity

// Unassigned days refer to their person by id only: the persons come from the person slice, through
// the person port of the unassignedday slice, loaded in one go for a list.
@Component
@Transactional
class UnassignedDayPersistenceAdapter(
    private val unassignedDayRepository: UnassignedDayRepository,
    private val personPort: PersonPort,
    private val entityManager: EntityManager,
) : UnassignedDayPersistencePort {
    override fun findAll(pageable: Pageable): Page<UnassignedDay> =
        unassignedDayRepository
            .findAll(pageable.toEntity())
            .toDomainPageOf { it.toDomain() }

    override fun findByCode(code: String): UnassignedDay? =
        unassignedDayRepository
            .findByCode(code)
            .toNullable()
            ?.let { listOf(it).toDomain().single() }

    override fun findByCodeForUpdate(code: String): UnassignedDay? =
        unassignedDayRepository
            .findByCode(code)
            .toNullable()
            ?.let(entityManager::locked)
            ?.let { listOf(it).toDomain().single() }

    override fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<UnassignedDay> = findAllByPerson(personPort.findByUuid(personUuid), pageable)

    override fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<UnassignedDay> = findAllByPerson(personPort.findByUserCode(userCode), pageable)

    private fun findAllByPerson(
        person: UnassignedDayPerson?,
        pageable: Pageable,
    ): Page<UnassignedDay> =
        if (person == null) {
            Page(totalPages = 0, totalElements = 0, content = emptyList())
        } else {
            unassignedDayRepository
                .findAllByPersonId(person.internalId, pageable.toEntity())
                .toDomainPageOf { entities -> entities.map { it.toDomain(person) } }
        }

    override fun findAllByStatus(status: ApprovalStatus): List<UnassignedDay> =
        unassignedDayRepository
            .findAllByStatus(status.toEntity())
            .toDomain()

    // The query fetches the days along, which repeats the unassigned days for each of them
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<UnassignedDay> =
        unassignedDayRepository
            .findAllActive(from, to)
            .toSet()
            .toDomain()

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<UnassignedDay> {
        val person = personPort.findByUuid(personUuid) ?: return emptyList()
        return unassignedDayRepository
            .findAllActiveByPerson(from, to, person.internalId)
            .toSet()
            .map { it.toDomain(person) }
    }

    override fun save(unassignedDay: UnassignedDay): UnassignedDay =
        unassignedDayRepository
            .save(unassignedDay.toEntity())
            .toDomain(unassignedDay.person)

    override fun deleteByCode(code: String) = unassignedDayRepository.deleteByCode(code)

    /** The domain unassigned days of [this] entities, with their persons loaded in one go. */
    private fun Iterable<UnassignedDayEntity>.toDomain(): List<UnassignedDay> {
        val persons = personPort.findAllByInternalIds(map { it.personId }.toSet()).associateBy { it.internalId }
        return map { it.toDomain(persons.getValue(it.personId)) }
    }
}
