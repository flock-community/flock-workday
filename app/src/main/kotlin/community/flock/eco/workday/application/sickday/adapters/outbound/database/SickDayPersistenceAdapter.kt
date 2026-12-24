package community.flock.eco.workday.application.sickday.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPageOf
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.sickday.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.sickday.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.sickday.domain.model.SickDayPerson
import community.flock.eco.workday.application.sickday.domain.ports.PersonPort
import community.flock.eco.workday.application.sickday.domain.ports.SickDayPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.sickday.adapters.outbound.database.model.SickDay as SickDayEntity

// A sick day refers to its person by id only: the persons come from the person slice, through the
// person port of the sickday slice, loaded in one go for a list of sick days.
@Component
@Transactional
class SickDayPersistenceAdapter(
    private val sickDayRepository: SickdayRepository,
    private val personPort: PersonPort,
    private val entityManager: EntityManager,
) : SickDayPersistencePort {
    override fun findAll(pageable: Pageable): Page<SickDay> =
        sickDayRepository
            .findAll(pageable.toEntity())
            .toDomainPageOf { it.toDomain() }

    override fun findByCode(code: String): SickDay? =
        sickDayRepository
            .findByCode(code)
            .toNullable()
            ?.let { listOf(it).toDomain().single() }

    override fun findByCodeForUpdate(code: String): SickDay? =
        sickDayRepository
            .findByCode(code)
            .toNullable()
            ?.let(entityManager::locked)
            ?.let { listOf(it).toDomain().single() }

    override fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<SickDay> = findAllByPerson(personPort.findByUuid(personUuid), pageable)

    override fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<SickDay> = findAllByPerson(personPort.findByUserCode(userCode), pageable)

    private fun findAllByPerson(
        person: SickDayPerson?,
        pageable: Pageable,
    ): Page<SickDay> =
        if (person == null) {
            Page(totalPages = 0, totalElements = 0, content = emptyList())
        } else {
            sickDayRepository
                .findAllByPersonId(person.internalId, pageable.toEntity())
                .toDomainPageOf { it.toDomain(person) }
        }

    override fun findAllByStatus(status: ApprovalStatus): List<SickDay> =
        sickDayRepository
            .findAllByStatus(status.toEntity())
            .toDomain()

    // The query fetches the days along, which repeats a sick day for each of them
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<SickDay> =
        sickDayRepository
            .findAllActive(from, to)
            .toSet()
            .toDomain()

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<SickDay> {
        val person = personPort.findByUuid(personUuid) ?: return emptyList()
        return sickDayRepository
            .findAllActiveByPerson(from, to, person.internalId)
            .toSet()
            .toDomain(person)
    }

    override fun save(sickDay: SickDay): SickDay =
        sickDayRepository
            .save(sickDay.toEntity())
            .toDomain(sickDay.person)

    override fun deleteByCode(code: String) = sickDayRepository.deleteByCode(code)

    /**
     * The domain sick days of [this] entities, with their persons loaded in one go. When all of
     * them are of one [person] that is known already, the persons are not loaded.
     */
    private fun Iterable<SickDayEntity>.toDomain(person: SickDayPerson? = null): List<SickDay> {
        val entities = toList()
        val persons =
            person?.let { mapOf(it.internalId to it) }
                ?: personPort.findAllByInternalIds(entities.mapNotNull { it.personId }.toSet()).associateBy { it.internalId }
        return entities.map { it.toDomain(it.personId?.let(persons::get)) }
    }
}
