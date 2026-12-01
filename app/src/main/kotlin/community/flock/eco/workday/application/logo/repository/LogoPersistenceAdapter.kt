package community.flock.eco.workday.application.logo.repository

import community.flock.eco.workday.application.common.util.toNullable
import community.flock.eco.workday.application.logo.domain.Logo
import community.flock.eco.workday.application.logo.domain.LogoPersistencePort
import community.flock.eco.workday.application.logo.mapper.toDomain
import community.flock.eco.workday.application.logo.mapper.toEntity
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Component
class LogoPersistenceAdapter(
    private val logoRepository: LogoRepository,
) : LogoPersistencePort {
    override fun findAll(): List<Logo> = logoRepository.findAll().map { it.toDomain() }

    override fun findById(id: UUID): Logo? =
        logoRepository
            .findById(id)
            .toNullable()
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
