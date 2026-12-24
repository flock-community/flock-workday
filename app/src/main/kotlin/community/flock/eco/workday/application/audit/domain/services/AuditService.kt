package community.flock.eco.workday.application.audit.domain.services

import community.flock.eco.workday.application.audit.domain.model.AuditAction
import community.flock.eco.workday.application.audit.domain.model.AuditActor
import community.flock.eco.workday.application.audit.domain.model.AuditLine
import community.flock.eco.workday.application.audit.domain.model.AuditRoute
import community.flock.eco.workday.application.audit.domain.ports.AuditContentPort
import community.flock.eco.workday.application.audit.domain.ports.AuditLinePersistencePort
import community.flock.eco.workday.application.audit.domain.ports.CurrentRequestPort
import community.flock.eco.workday.application.audit.domain.ports.UserPort
import java.time.Instant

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
        auditLineRepository.add(
            AuditLine(
                occurredAt = Instant.now(),
                actor = currentRequest.userCode()?.let { AuditActor(code = it, name = userPort.findNameByCode(it)) },
                route = AuditRoute.UNKNOWN,
                action = action,
                itemType = type,
                itemId = id,
                content = content,
                requestId = currentRequest.id(),
            ),
        )
    }
}
