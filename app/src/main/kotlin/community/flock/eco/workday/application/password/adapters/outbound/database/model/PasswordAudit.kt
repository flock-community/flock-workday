package community.flock.eco.workday.application.password.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.model.AbstractIdEntity
import jakarta.persistence.Entity
import java.time.Instant

/**
 * A line of the audit trail of the password manager. [entryCode] and [userCode] are plain
 * codes, not relations: the line stays when the entry or the user is gone. [agent] is the
 * key of the agent that logged in with the entry; [userCode] is then the owner of the entry.
 */
@Entity
class PasswordAudit(
    id: Long = 0,
    val entryCode: String,
    val action: String,
    val userCode: String,
    val occurredAt: Instant,
    val agent: String? = null,
) : AbstractIdEntity(id)
