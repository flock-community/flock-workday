package community.flock.eco.workday.application.logo.domain

import community.flock.eco.workday.application.common.domain.ImageContentType
import java.time.Instant
import java.util.UUID

sealed class LogoValidationException(
    override val message: String,
) : RuntimeException(message)

class LogoInvalidInputException(
    message: String,
) : LogoValidationException(message)

class LogoNameInUseException(
    name: String,
) : LogoValidationException("There already is a logo named '$name'")

class LogoService(
    private val logoRepository: LogoPersistencePort,
) {
    /** By name, ignoring case: bol.com among the B's. */
    fun findAll(): List<Logo> = logoRepository.findAll().sortedBy { it.name.lowercase() }

    fun findById(id: UUID): Logo? = logoRepository.findById(id)

    fun exists(id: UUID): Boolean = logoRepository.existsById(id)

    fun create(
        name: String,
        image: ByteArray,
    ): Logo = save(null, name, image)

    /** Renames the logo and, when an [image] is given, replaces its image. */
    fun update(
        id: UUID,
        name: String,
        image: ByteArray?,
    ): Logo? = findById(id)?.let { save(it, name, image) }

    fun delete(id: UUID): Boolean = logoRepository.delete(id)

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
        return logoRepository.save(
            Logo(
                id = existing?.id ?: UUID.randomUUID(),
                name = trimmed,
                contentType = contentType,
                data = data,
                updatedAt = Instant.now(),
            ),
        )
    }
}
