package community.flock.eco.workday.application.unassignedday.adapters.outbound.database.mappers

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDay
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDayPerson
import community.flock.eco.workday.application.unassignedday.adapters.outbound.database.model.UnassignedDay as UnassignedDayEntity

/** The domain unassigned days of [this] entity; [person] is the person its person id refers to. */
fun UnassignedDayEntity.toDomain(person: UnassignedDayPerson): UnassignedDay =
    UnassignedDay(
        internalId = id,
        code = code,
        from = from,
        to = to,
        hours = hours,
        days = days?.toList(),
        description = description,
        status = status.toDomain(),
        person = person,
    )

fun UnassignedDay.toEntity(): UnassignedDayEntity =
    UnassignedDayEntity(
        id = internalId,
        code = code,
        from = from,
        to = to,
        hours = hours,
        days = days?.toMutableList(),
        description = description,
        status = status.toEntity(),
        personId = person.internalId,
    )
