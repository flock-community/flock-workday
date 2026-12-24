package community.flock.eco.workday.application.audit.adapters.outbound.database.mappers

import community.flock.eco.workday.application.audit.adapters.outbound.database.model.AuditLog
import community.flock.eco.workday.application.audit.domain.model.AuditLine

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
        item = content.item,
        changes = content.changes,
        requestId = requestId,
    )
