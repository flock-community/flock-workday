package community.flock.eco.workday.application.password.domain.ports

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.password.domain.model.PasswordEntry

interface PasswordPersistencePort {
    /**
     * The entries the user with [userCode] may see: their own and the shared ones. With a
     * [search] text only those that have it in the name, the address or the username.
     */
    fun findAllVisibleTo(
        userCode: String,
        search: String?,
        pageable: Pageable,
    ): Page<PasswordEntry>

    fun findByCode(code: String): PasswordEntry?

    /** The entries whose website may be on [host]: at least those whose url contains it. */
    fun findAllForHost(host: String): List<PasswordEntry>

    /** Saves [entry]; a new one has internal id 0. */
    fun save(entry: PasswordEntry): PasswordEntry

    fun deleteByCode(code: String)
}
