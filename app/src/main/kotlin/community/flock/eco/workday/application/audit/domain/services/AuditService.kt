package community.flock.eco.workday.application.audit.domain.services

import community.flock.eco.workday.application.audit.domain.model.AuditAction
import community.flock.eco.workday.application.audit.domain.model.AuditActor
import community.flock.eco.workday.application.audit.domain.model.AuditContent
import community.flock.eco.workday.application.audit.domain.model.AuditLine
import community.flock.eco.workday.application.audit.domain.model.AuditRoute
import community.flock.eco.workday.application.audit.domain.ports.AuditContentPort
import community.flock.eco.workday.application.audit.domain.ports.AuditLinePersistencePort
import community.flock.eco.workday.application.audit.domain.ports.CurrentRequestPort
import community.flock.eco.workday.application.audit.domain.ports.UserPort
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * The audit trail: who changed what. Nothing gets into it by itself; every slice reports its
 * changes with [record], through a port of its own.
 */
class AuditService(
    private val auditLineRepository: AuditLinePersistencePort,
    private val contentPort: AuditContentPort,
    private val currentRequest: CurrentRequestPort,
    private val userPort: UserPort,
) {
    /**
     * Adds a line about the item of [type] with [id]: created without an [old] state, deleted
     * without a [new] one, and otherwise updated. An update that changed nothing gets no line.
     *
     * Call it in the transaction of the change itself, so that there is never one without the other.
     */
    fun record(
        type: String,
        id: String,
        old: Any?,
        new: Any?,
    ) {
        val (action, content) =
            when {
                old != null && new != null -> AuditAction.UPDATED to contentPort.of(old, new)
                new != null -> AuditAction.CREATED to contentPort.of(new)
                old != null -> AuditAction.DELETED to contentPort.of(old)
                else -> throw IllegalArgumentException("A change of $type $id needs an old or a new state")
            }
        if (action == AuditAction.UPDATED && content.changes == null) return
        add(type, id, action, content)
    }

    /**
     * Adds a line that the current user, the item of [type] with [id], logged in. [login] is what
     * the line holds of it. Ask [isLoginRecorded] first.
     */
    fun recordLogin(
        type: String,
        id: String,
        login: Any,
    ) = add(type, id, AuditAction.LOGGED_IN, contentPort.of(login))

    /**
     * Whether the login of the current request needs no line anymore. On the website every login
     * gets one. A program logs in with every request, so there it is the first of the day, for
     * each user, route and client.
     */
    fun isLoginRecorded(): Boolean {
        val route = currentRequest.route()
        val userCode = currentRequest.userCode()
        if (route == AuditRoute.WEBSITE || userCode == null) return false
        val today = LocalDate.now(ZONE).atStartOfDay(ZONE).toInstant()
        return auditLineRepository.existsLogin(userCode, route, currentRequest.clientId(), since = today)
    }

    private fun add(
        type: String,
        id: String,
        action: AuditAction,
        content: AuditContent,
    ) {
        auditLineRepository.add(
            AuditLine(
                occurredAt = Instant.now(),
                actor = currentRequest.userCode()?.let { AuditActor(code = it, name = userPort.findNameByCode(it)) },
                route = currentRequest.route(),
                clientId = currentRequest.clientId(),
                action = action,
                itemType = type,
                itemId = id,
                content = content,
                requestId = currentRequest.id(),
            ),
        )
    }

    private companion object {
        /** Where a day starts. */
        val ZONE: ZoneId = ZoneId.of("Europe/Amsterdam")
    }
}
