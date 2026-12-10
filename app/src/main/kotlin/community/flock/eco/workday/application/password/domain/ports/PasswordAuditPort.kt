package community.flock.eco.workday.application.password.domain.ports

import community.flock.eco.workday.application.password.domain.model.PasswordAuditEvent

/** The audit trail of the password manager. It is only ever added to. */
interface PasswordAuditPort {
    fun record(event: PasswordAuditEvent)

    /** The latest events of the entry with [entryCode], newest first. */
    fun findLatestByEntryCode(entryCode: String): List<PasswordAuditEvent>
}
