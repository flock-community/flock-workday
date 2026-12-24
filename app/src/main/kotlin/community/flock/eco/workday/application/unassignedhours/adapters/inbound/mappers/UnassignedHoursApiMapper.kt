package community.flock.eco.workday.application.unassignedhours.adapters.inbound.mappers

import community.flock.eco.workday.application.unassignedhours.domain.model.UnassignedHours
import community.flock.eco.workday.application.unassignedhours.domain.model.UnassignedHoursForm
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.api.model.UnassignedHours as UnassignedHoursApi
import community.flock.eco.workday.api.model.UnassignedHoursForm as UnassignedHoursFormApi

fun UnassignedHours.produce(): UnassignedHoursApi =
    UnassignedHoursApi(
        id = internalId,
        code = code,
        personId = person.uuid.toString(),
        from = from.toString(),
        to = to.toString(),
        hours = hours,
        days = days,
        description = description,
    )

fun UnassignedHoursFormApi.consume(): UnassignedHoursForm =
    UnassignedHoursForm(
        from = LocalDate.parse(from),
        to = LocalDate.parse(to),
        hours = hours,
        days = days,
        description = description,
        personId = UUID.fromString(personId),
    )
