package community.flock.eco.workday.application.audit.adapters.outbound.database.mappers

import community.flock.eco.workday.application.audit.adapters.outbound.database.model.AuditLog
import community.flock.eco.workday.application.audit.domain.model.AuditAction
import community.flock.eco.workday.application.audit.domain.model.AuditActor
import community.flock.eco.workday.application.audit.domain.model.AuditContent
import community.flock.eco.workday.application.audit.domain.model.AuditLine
import community.flock.eco.workday.application.audit.domain.model.AuditRoute

fun AuditLine.toEntity() =
    AuditLog(
        occurredAt = occurredAt,
        actorCode = actor?.code,
        actorName = actor?.name,
        route = route.name,
        clientId = clientId,
        action = action.name,
        itemType = itemType,
        itemId = itemId,
        itemCode = content.itemCode,
        personUuid = content.personUuid,
        oldItem = content.old,
        newItem = content.new,
        changes = content.changes,
        requestId = requestId,
    )

fun AuditLog.toDomain() =
    AuditLine(
        occurredAt = occurredAt,
        actor = actorCode?.let { AuditActor(code = it, name = actorName) },
        route = AuditRoute.valueOf(route),
        clientId = clientId,
        action = AuditAction.valueOf(action),
        itemType = itemType,
        itemId = itemId,
        content = AuditContent(itemCode = itemCode, personUuid = personUuid, old = oldItem, new = newItem, changes = changes),
        requestId = requestId,
    )
