package community.flock.eco.workday.application.user.adapters.outbound.audit

import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.model.UserAccount
import community.flock.eco.workday.application.user.domain.model.UserAccountKey
import community.flock.eco.workday.application.user.domain.model.UserAccountOauth
import community.flock.eco.workday.application.user.domain.model.UserAccountPassword
import community.flock.eco.workday.application.user.domain.model.UserGroup
import community.flock.eco.workday.application.user.domain.model.UserLogin
import community.flock.eco.workday.application.user.domain.ports.AuditPort
import org.springframework.stereotype.Component

// The user slice reports its changes to the domain service of the audit slice
@Component
class UserAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: User?,
        new: User?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "USER", id = item.internalId.toString(), old = old, new = new)
    }

    override fun recordAccount(
        old: UserAccount?,
        new: UserAccount?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = item.auditType(), id = item.internalId.toString(), old = old, new = new)
    }

    override fun recordGroup(
        old: UserGroup?,
        new: UserGroup?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "USER_GROUP", id = item.internalId.toString(), old = old, new = new)
    }

    override fun isLoginRecorded(): Boolean = auditService.isLoginRecorded()

    override fun recordLogin(login: UserLogin) = auditService.recordLogin(type = "USER", id = login.internalId.toString(), login = login)

    private fun UserAccount.auditType(): String =
        when (this) {
            is UserAccountPassword -> "USER_ACCOUNT_PASSWORD"
            is UserAccountOauth -> "USER_ACCOUNT_OAUTH"
            is UserAccountKey -> "USER_ACCOUNT_KEY"
        }
}
