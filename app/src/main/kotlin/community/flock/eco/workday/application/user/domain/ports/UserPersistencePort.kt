package community.flock.eco.workday.application.user.domain.ports

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.model.UserForm

interface UserPersistencePort {
    fun findAll(): List<User>

    /** The users whose name or email contains the given text, ignoring case. */
    fun findAllByNameOrEmail(
        name: String,
        email: String,
        pageable: Pageable,
    ): Page<User>

    fun findAllByCodeIn(codes: Set<String>): List<User>

    fun findAllByInternalIds(ids: Set<Long>): List<User>

    fun findByCode(code: String): User?

    /** As [findByCode], locked until the end of the unit of work: what the audit trail compares a change with. */
    fun findByCodeForUpdate(code: String): User?

    /** Ignores case. */
    fun findByEmail(email: String): User?

    fun create(form: UserForm): User

    fun updateIfExists(
        code: String,
        form: UserForm,
    ): User?

    /** Deletes the user with its accounts, and takes it out of its groups. */
    fun deleteByCode(code: String)
}
