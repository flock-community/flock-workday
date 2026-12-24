package community.flock.eco.workday.application.unassignedhours.adapters.outbound.database.mappers

import community.flock.eco.workday.application.unassignedhours.domain.model.UnassignedHours
import community.flock.eco.workday.application.unassignedhours.domain.model.UnassignedHoursPerson
import community.flock.eco.workday.application.unassignedhours.adapters.outbound.database.model.UnassignedHours as UnassignedHoursEntity

/** The domain unassigned hours of [this] entity; [person] is the person its person id refers to. */
fun UnassignedHoursEntity.toDomain(person: UnassignedHoursPerson): UnassignedHours =
    UnassignedHours(
        internalId = id,
        code = code,
        from = from,
        to = to,
        hours = hours,
        days = days?.toList(),
        description = description,
        person = person,
    )

fun UnassignedHours.toEntity(): UnassignedHoursEntity =
    UnassignedHoursEntity(
        id = internalId,
        code = code,
        from = from,
        to = to,
        hours = hours,
        days = days?.toMutableList(),
        description = description,
        personId = person.internalId,
    )
