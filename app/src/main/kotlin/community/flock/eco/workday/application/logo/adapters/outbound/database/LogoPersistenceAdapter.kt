package community.flock.eco.workday.application.logo.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.logo.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.logo.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.logo.domain.model.Logo
import community.flock.eco.workday.application.logo.domain.ports.LogoPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Component
class LogoPersistenceAdapter(
    private val logoRepository: LogoRepository,
    private val entityManager: EntityManager,
) : LogoPersistencePort {
    override fun findAll(): List<Logo> = logoRepository.findAll().map { it.toDomain() }

    override fun findById(id: UUID): Logo? =
        logoRepository
            .findById(id)
            .toNullable()
            ?.toDomain()

    // It joins the transaction of the caller; without one there is nothing to hold the lock
    @Transactional
    override fun findByIdForUpdate(id: UUID): Logo? =
        logoRepository
            .findById(id)
            .toNullable()
            ?.let(entityManager::locked)
            ?.toDomain()

    override fun existsById(id: UUID): Boolean = logoRepository.existsById(id)

    override fun findByNameIgnoreCase(name: String): Logo? = logoRepository.findByNameIgnoreCase(name)?.toDomain()

    @Transactional
    override fun save(logo: Logo): Logo =
        logoRepository
            .save(logo.toEntity())
            .toDomain()

    @Transactional
    override fun delete(id: UUID): Boolean {
        if (!logoRepository.existsById(id)) return false
        logoRepository.clearFromExperiences(id)
        logoRepository.deleteById(id)
        return true
    }
}
