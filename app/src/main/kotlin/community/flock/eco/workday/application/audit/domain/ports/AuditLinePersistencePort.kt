package community.flock.eco.workday.application.audit.domain.ports

import community.flock.eco.workday.application.audit.domain.model.AuditLine

/** The audit trail can be added to, but not changed: there is no update and no delete. */
fun interface AuditLinePersistencePort {
    /** Adds [line] in the transaction of the caller, and fails when there is none. */
    fun add(line: AuditLine)
}
