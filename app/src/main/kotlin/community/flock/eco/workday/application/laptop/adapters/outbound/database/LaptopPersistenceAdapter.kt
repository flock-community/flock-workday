package community.flock.eco.workday.application.laptop.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPageOf
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.laptop.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.laptop.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.laptop.domain.model.Laptop
import community.flock.eco.workday.application.laptop.domain.model.LaptopPerson
import community.flock.eco.workday.application.laptop.domain.ports.LaptopPersistencePort
import community.flock.eco.workday.application.laptop.domain.ports.PersonPort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import community.flock.eco.workday.application.laptop.adapters.outbound.database.model.Laptop as LaptopEntity

// A laptop refers to its person by id only: the persons come from the person slice, through the
// person port of the laptop slice, loaded in one go for a list of laptops.
@Component
@Transactional
class LaptopPersistenceAdapter(
    private val laptopRepository: LaptopRepository,
    private val personPort: PersonPort,
    private val entityManager: EntityManager,
) : LaptopPersistencePort {
    override fun findAll(pageable: Pageable): Page<Laptop> =
        laptopRepository
            .findAll(pageable.toEntity())
            .toDomainPageOf { it.toDomain() }

    override fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<Laptop> {
        val person = personPort.findByUuid(personUuid) ?: return Page(totalPages = 0, totalElements = 0, content = emptyList())
        return laptopRepository
            .findAllByPersonId(person.internalId, pageable.toEntity())
            .toDomainPageOf { it.toDomain(person) }
    }

    override fun findAllByUserCode(userCode: String): List<Laptop> {
        val person = personPort.findByUserCode(userCode) ?: return emptyList()
        return laptopRepository
            .findAllByPersonIdOrderByNameAsc(person.internalId)
            .toDomain(person)
    }

    override fun findByCode(code: String): Laptop? = laptopRepository.findByCode(code)?.let { listOf(it).toDomain().single() }

    override fun findByCodeForUpdate(code: String): Laptop? =
        laptopRepository.findByCode(code)?.let(entityManager::locked)?.let {
            listOf(it).toDomain().single()
        }

    override fun findBySerialNumberIgnoreCase(serialNumber: String): Laptop? =
        laptopRepository.findBySerialNumberIgnoreCase(serialNumber)?.let { listOf(it).toDomain().single() }

    override fun save(laptop: Laptop): Laptop =
        laptopRepository
            .save(laptop.toEntity())
            .toDomain(laptop.person)

    override fun deleteByCode(code: String) = laptopRepository.deleteByCode(code)

    /**
     * The domain laptops of [this] entities, with their persons loaded in one go. When all of
     * them are of one [person] that is known already, the persons are not loaded.
     */
    private fun List<LaptopEntity>.toDomain(person: LaptopPerson? = null): List<Laptop> {
        val persons =
            person?.let { mapOf(it.internalId to it) }
                ?: personPort.findAllByInternalIds(mapNotNull { it.personId }.toSet()).associateBy { it.internalId }
        return map { it.toDomain(it.personId?.let(persons::get)) }
    }
}
