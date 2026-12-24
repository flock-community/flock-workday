package community.flock.eco.workday.application.user.domain.ports

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.user.domain.model.UserGroup

interface UserGroupPersistencePort {
    /** The groups whose name contains the given text, ignoring case. */
    fun findAllByName(
        name: String,
        pageable: Pageable,
    ): Page<UserGroup>

    fun findByCode(code: String): UserGroup?

    /** As [findByCode], locked until the end of the unit of work: what the audit trail compares a change with. */
    fun findByCodeForUpdate(code: String): UserGroup?

    /** The groups the user with [userCode] is in, locked as with [findByCodeForUpdate]. */
    fun findAllByUserCodeForUpdate(userCode: String): List<UserGroup>

    fun create(
        name: String,
        userCodes: Set<String>,
    ): UserGroup

    /** Saves the group under a new name; [userCodes] replaces its users, null keeps them. */
    fun updateIfExists(
        code: String,
        name: String,
        userCodes: Set<String>?,
    ): UserGroup?

    fun deleteByCode(code: String)
}
