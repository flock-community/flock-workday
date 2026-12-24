package community.flock.eco.workday.application.user.domain.ports

import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.model.UserAccount
import community.flock.eco.workday.application.user.domain.model.UserGroup
import community.flock.eco.workday.application.user.domain.model.UserLogin

/**
 * The audit trail of the audit slice, as the user slice uses it. It gets the state from before a
 * change and the one after, in the same unit of work: no old state for something new, and no
 * new state for something deleted.
 */
interface AuditPort {
    fun record(
        old: User?,
        new: User?,
    )

    fun recordAccount(
        old: UserAccount?,
        new: UserAccount?,
    )

    fun recordGroup(
        old: UserGroup?,
        new: UserGroup?,
    )

    /** Whether the login of the current request needs no line anymore, as a program logs in with every request. */
    fun isLoginRecorded(): Boolean

    fun recordLogin(login: UserLogin)
}
