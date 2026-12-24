package community.flock.eco.workday.application.user.domain.services

import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.user.domain.model.UserLogin
import community.flock.eco.workday.application.user.domain.ports.AuditPort
import community.flock.eco.workday.application.user.domain.ports.UserPersistencePort

class UserLoginService(
    private val userRepository: UserPersistencePort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    /**
     * Reports to the audit trail that the user with [code] logged in, unless this login is in it
     * already. The user is locked, so that requests at the same time add one line together.
     */
    fun loggedIn(code: String) {
        if (audit.isLoginRecorded()) return
        transaction.inTransaction {
            userRepository
                .findByCodeForUpdate(code)
                ?.takeUnless { audit.isLoginRecorded() }
                ?.let { audit.recordLogin(UserLogin(it.internalId, it.code, it.name, it.email)) }
        }
    }
}
