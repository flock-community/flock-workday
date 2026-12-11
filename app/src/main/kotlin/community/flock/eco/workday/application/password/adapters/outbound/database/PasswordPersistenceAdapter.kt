package community.flock.eco.workday.application.password.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.password.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.password.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.password.domain.model.PasswordEntry
import community.flock.eco.workday.application.password.domain.ports.PasswordPersistencePort
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional
class PasswordPersistenceAdapter(
    private val passwordEntryRepository: PasswordEntryRepository,
) : PasswordPersistencePort {
    override fun findAllVisibleTo(
        userCode: String,
        search: String?,
        pageable: Pageable,
    ): Page<PasswordEntry> =
        when (search) {
            null -> passwordEntryRepository.findAllVisibleTo(userCode, pageable.toEntity())
            else -> passwordEntryRepository.searchAllVisibleTo(userCode, search.toLikePattern(), pageable.toEntity())
        }.toDomainPage { toDomain() }

    override fun findByCode(code: String): PasswordEntry? = passwordEntryRepository.findByCode(code)?.toDomain()

    override fun findAllForHost(host: String): List<PasswordEntry> =
        passwordEntryRepository.findAllWithUrlContaining(host.lowercase()).map { it.toDomain() }

    override fun save(entry: PasswordEntry): PasswordEntry = passwordEntryRepository.save(entry.toEntity()).toDomain()

    override fun deleteByCode(code: String) = passwordEntryRepository.deleteByCode(code)

    /** Anywhere in the text, ignoring case; what the user typed is taken literally. */
    private fun String.toLikePattern(): String =
        "%" +
            lowercase()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_") +
            "%"
}
