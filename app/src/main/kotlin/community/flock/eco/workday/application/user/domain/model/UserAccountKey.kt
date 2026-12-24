package community.flock.eco.workday.application.user.domain.model

import community.flock.eco.workday.application.common.domain.model.AuditSecret
import java.time.LocalDateTime

class UserAccountKey(
    internalId: Long,
    userCode: String,
    created: LocalDateTime,
    @AuditSecret
    val key: String,
    val label: String?,
) : UserAccount(internalId, userCode, created)
