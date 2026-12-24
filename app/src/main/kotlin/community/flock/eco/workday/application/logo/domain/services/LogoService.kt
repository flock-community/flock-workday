package community.flock.eco.workday.application.logo.domain.services

import community.flock.eco.workday.application.common.domain.model.ImageContentType
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.logo.domain.model.Logo
import community.flock.eco.workday.application.logo.domain.model.LogoInvalidInputException
import community.flock.eco.workday.application.logo.domain.model.LogoNameInUseException
import community.flock.eco.workday.application.logo.domain.ports.AuditPort
import community.flock.eco.workday.application.logo.domain.ports.LogoPersistencePort
import java.time.Instant
import java.util.UUID

class LogoService(
    private val logoRepository: LogoPersistencePort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    /** By name, ignoring case: bol.com among the B's. */
    fun findAll(): List<Logo> = logoRepository.findAll().sortedBy { it.name.lowercase() }

    fun findById(id: UUID): Logo? = logoRepository.findById(id)

    fun exists(id: UUID): Boolean = logoRepository.existsById(id)

    fun create(
        name: String,
        image: ByteArray,
    ): Logo = transaction.inTransaction { save(null, name, image) }

    /** Renames the logo and, when an [image] is given, replaces its image. */
    fun update(
        id: UUID,
        name: String,
        image: ByteArray?,
    ): Logo? = transaction.inTransaction { logoRepository.findByIdForUpdate(id)?.let { save(it, name, image) } }

    /** Deletes the logo and takes it off the CVs that show it; whether there was one. */
    fun delete(id: UUID): Boolean =
        transaction.inTransaction {
            val existing = logoRepository.findByIdForUpdate(id)
            logoRepository.delete(id).also { audit.record(old = existing, new = null) }
        }

    private fun save(
        existing: Logo?,
        name: String,
        image: ByteArray?,
    ): Logo {
        val trimmed = name.trim()
        logoRepository
            .findByNameIgnoreCase(trimmed)
            ?.takeIf { it.id != existing?.id }
            ?.let { throw LogoNameInUseException(trimmed) }
        val data = image ?: existing?.data ?: throw LogoInvalidInputException("image is required")
        if (data.size > Logo.MAX_SIZE) throw LogoInvalidInputException("image may be at most ${Logo.MAX_SIZE / 1024} KB")
        val contentType = ImageContentType.of(data) ?: throw LogoInvalidInputException("image must be a PNG, JPEG, GIF, WebP or SVG")
        return logoRepository
            .save(
                Logo(
                    id = existing?.id ?: UUID.randomUUID(),
                    name = trimmed,
                    contentType = contentType,
                    data = data,
                    updatedAt = Instant.now(),
                ),
            ).also { audit.record(old = existing, new = it) }
    }
}
