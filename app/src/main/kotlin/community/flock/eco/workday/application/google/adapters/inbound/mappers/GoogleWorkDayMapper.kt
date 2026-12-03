package community.flock.eco.workday.application.google.adapters.inbound.mappers

import community.flock.eco.workday.application.google.domain.model.ExportedWorkDay
import community.flock.eco.workday.application.workday.domain.model.WorkDay

/** A work day of the workday slice as the export uses it. */
fun WorkDay.toExport(): ExportedWorkDay =
    ExportedWorkDay(
        code = code,
        from = from,
        to = to,
        days = days,
        personFullName = assignment.person.getFullName(),
        personLastname = assignment.person.lastname,
        personUserCode = assignment.person.userCode,
        clientName = assignment.client.name,
        clientCode = assignment.client.code,
        role = assignment.role,
        assignmentFrom = assignment.from,
        assignmentTo = assignment.to,
    )
