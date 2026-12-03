package community.flock.eco.workday.application.sickday.adapters.outbound.database.mappers

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.domain.model.Status
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.sickday.adapters.outbound.person.toSickDayPerson
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import java.time.LocalDate
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity
import community.flock.eco.workday.application.sickday.adapters.outbound.database.model.SickDay as SickDayEntity

fun SickDayEntity.toDomain(): SickDay {
    // sick_day columns lack NOT NULL; JPA can hydrate null into these non-null properties.
    val person: PersonEntity? = person
    val from: LocalDate? = from
    val to: LocalDate? = to
    val status: Status? = status
    return SickDay(
        internalId = id,
        code = code,
        from = from,
        to = to,
        hours = hours,
        days = days?.toList(),
        description = description,
        status = status?.toDomain(),
        person = person?.toDomain()?.toSickDayPerson(),
    )
}

/** The entity to save for [this] sick day, which has a period and a status; [person] is the entity of the person it is of. */
fun SickDay.toEntity(person: PersonEntity): SickDayEntity =
    SickDayEntity(
        id = internalId,
        code = code,
        from = from ?: error("Sick day $code has no start"),
        to = to ?: error("Sick day $code has no end"),
        hours = hours,
        days = days?.toMutableList(),
        description = description,
        status = status?.toEntity() ?: error("Sick day $code has no status"),
        person = person,
    )
