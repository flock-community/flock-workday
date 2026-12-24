package community.flock.eco.workday.application.user.domain.model

import community.flock.eco.workday.application.common.domain.model.AuditSecret
import java.time.LocalDateTime

class UserAccountPassword(
    internalId: Long,
    userCode: String,
    created: LocalDateTime,
    @AuditSecret
    val secret: String? = null, // NOTE: do not expose secret in controllers!
    @AuditSecret
    val resetCode: String? = null, // NOTE: do not expose resetCode in controllers!
) : UserAccount(internalId, userCode, created)
