package community.flock.eco.workday.application.audit.domain.ports

import community.flock.eco.workday.application.audit.domain.model.AuditActor
import community.flock.eco.workday.application.audit.domain.model.AuditFilter
import community.flock.eco.workday.application.audit.domain.model.AuditLine
import community.flock.eco.workday.application.audit.domain.model.AuditRoute
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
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

    /** The lines that fit [filter] and are from [from] up to [until], by id and newest first. */
    fun findAll(
        filter: AuditFilter,
        from: Instant?,
        until: Instant?,
        pageable: Pageable,
    ): Page<Pair<Long, AuditLine>>

    fun findById(id: Long): AuditLine?

    /** Everyone who is in the audit trail, with their latest name. */
    fun findAllActors(): List<AuditActor>
}
