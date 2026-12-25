package community.flock.eco.workday.application.audit.adapters.inbound.mappers

import community.flock.eco.workday.application.audit.domain.model.AuditActor
import community.flock.eco.workday.application.audit.domain.model.AuditChange
import community.flock.eco.workday.application.audit.domain.model.AuditEntry
import community.flock.eco.workday.api.model.AuditAction as AuditActionApi
import community.flock.eco.workday.api.model.AuditChange as AuditChangeApi
import community.flock.eco.workday.api.model.AuditLine as AuditLineApi
import community.flock.eco.workday.api.model.AuditLineDetails as AuditLineDetailsApi
import community.flock.eco.workday.api.model.AuditRoute as AuditRouteApi
import community.flock.eco.workday.api.model.AuditUser as AuditUserApi

fun AuditEntry.produce() =
    AuditLineApi(
        id = id,
        occurredAt = line.occurredAt.toString(),
        user = line.actor?.produce(),
        route = AuditRouteApi.valueOf(line.route.name),
        clientId = line.clientId,
        action = AuditActionApi.valueOf(line.action.name),
        itemType = line.itemType,
        itemId = line.itemId,
        itemCode = line.content.itemCode,
        itemName = description.itemName,
        personId = line.content.personUuid,
        personName = description.personName,
        changedFields = description.changes.map { it.path },
    )

fun AuditEntry.produceDetails() =
    AuditLineDetailsApi(
        line = produce(),
        oldItem = line.content.old,
        newItem = line.content.new,
        changes = description.changes.map { it.produce() },
        requestId = line.requestId.toString(),
    )

fun AuditActor.produce() = AuditUserApi(code = code, name = name)

private fun AuditChange.produce() = AuditChangeApi(path = path, old = old, new = new)
