package community.flock.eco.workday.application.audit.domain.ports

import community.flock.eco.workday.application.audit.domain.model.AuditLine
import community.flock.eco.workday.application.audit.domain.model.AuditRoute
import java.time.Instant

/** The audit trail can be added to, but not changed: there is no update and no delete. */
interface AuditLinePersistencePort {
    /** Adds [line] in the transaction of the caller, and fails when there is none. */
    fun add(line: AuditLine)

    /** Whether the user with [actorCode] logged in by [route] and [clientId] at or after [since]. */
    fun existsLogin(
        actorCode: String,
        route: AuditRoute,
        clientId: String?,
        since: Instant,
    ): Boolean
}
