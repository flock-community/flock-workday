package community.flock.eco.workday.application.unassignedhours.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPageOf
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.unassignedhours.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.unassignedhours.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.unassignedhours.domain.model.UnassignedHours
import community.flock.eco.workday.application.unassignedhours.domain.model.UnassignedHoursPerson
import community.flock.eco.workday.application.unassignedhours.domain.ports.PersonPort
import community.flock.eco.workday.application.unassignedhours.domain.ports.UnassignedHoursPersistencePort
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.unassignedhours.adapters.outbound.database.model.UnassignedHours as UnassignedHoursEntity

// Unassigned hours refer to their person by id only: the persons come from the person slice, through
// the person port of the unassignedhours slice, loaded in one go for a list.
@Component
@Transactional
class UnassignedHoursPersistenceAdapter(
    private val unassignedHoursRepository: UnassignedHoursRepository,
    private val personPort: PersonPort,
) : UnassignedHoursPersistencePort {
    override fun findAll(pageable: Pageable): Page<UnassignedHours> =
        unassignedHoursRepository
            .findAll(pageable.toEntity())
            .toDomainPageOf { it.toDomain() }

    override fun findByCode(code: String): UnassignedHours? =
        unassignedHoursRepository
            .findByCode(code)
            .toNullable()
            ?.let { listOf(it).toDomain().single() }

    override fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<UnassignedHours> = findAllByPerson(personPort.findByUuid(personUuid), pageable)

    override fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<UnassignedHours> = findAllByPerson(personPort.findByUserCode(userCode), pageable)

    private fun findAllByPerson(
        person: UnassignedHoursPerson?,
        pageable: Pageable,
    ): Page<UnassignedHours> =
        if (person == null) {
            Page(totalPages = 0, totalElements = 0, content = emptyList())
        } else {
            unassignedHoursRepository
                .findAllByPersonId(person.internalId, pageable.toEntity())
                .toDomainPageOf { entities -> entities.map { it.toDomain(person) } }
        }

    // The query fetches the days along, which repeats the unassigned hours for each of them
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<UnassignedHours> =
        unassignedHoursRepository
            .findAllActive(from, to)
            .toSet()
            .toDomain()

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<UnassignedHours> {
        val person = personPort.findByUuid(personUuid) ?: return emptyList()
        return unassignedHoursRepository
            .findAllActiveByPerson(from, to, person.internalId)
            .toSet()
            .map { it.toDomain(person) }
    }

    override fun save(unassignedHours: UnassignedHours): UnassignedHours =
        unassignedHoursRepository
            .save(unassignedHours.toEntity())
            .toDomain(unassignedHours.person)

    override fun deleteByCode(code: String) = unassignedHoursRepository.deleteByCode(code)

    /** The domain unassigned hours of [this] entities, with their persons loaded in one go. */
    private fun Iterable<UnassignedHoursEntity>.toDomain(): List<UnassignedHours> {
        val persons = personPort.findAllByInternalIds(map { it.personId }.toSet()).associateBy { it.internalId }
        return map { it.toDomain(persons.getValue(it.personId)) }
    }
}
