package community.flock.eco.workday.application.laptop

import community.flock.eco.workday.application.common.toDomainPage
import community.flock.eco.workday.application.common.toEntity
import community.flock.eco.workday.domain.common.Page
import community.flock.eco.workday.domain.common.Pageable
import community.flock.eco.workday.domain.laptop.Laptop
import community.flock.eco.workday.domain.laptop.LaptopPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import community.flock.eco.workday.application.person.Person as PersonEntity

@Component
@Transactional
class LaptopPersistenceAdapter(
    private val laptopRepository: LaptopRepository,
    private val entityManager: EntityManager,
) : LaptopPersistencePort {
    override fun findAll(pageable: Pageable): Page<Laptop> =
        laptopRepository
            .findAll(pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<Laptop> =
        laptopRepository
            .findAllByPersonUuid(personUuid, pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllByUserCode(userCode: String): List<Laptop> =
        laptopRepository
            .findAllByPersonUserCodeOrderByNameAsc(userCode)
            .map { it.toDomain() }

    override fun findByCode(code: String): Laptop? = laptopRepository.findByCode(code)?.toDomain()

    override fun findBySerialNumberIgnoreCase(serialNumber: String): Laptop? =
        laptopRepository.findBySerialNumberIgnoreCase(serialNumber)?.toDomain()

    override fun save(laptop: Laptop): Laptop {
        val person = laptop.person?.let { entityManager.getReference(PersonEntity::class.java, it.internalId) }
        return laptopRepository
            .save(laptop.toEntity(person))
            .toDomain()
    }

    override fun deleteByCode(code: String) = laptopRepository.deleteByCode(code)
}
