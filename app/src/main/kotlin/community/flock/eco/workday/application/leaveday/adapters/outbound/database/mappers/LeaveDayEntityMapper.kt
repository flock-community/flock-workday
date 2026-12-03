package community.flock.eco.workday.application.leaveday.adapters.outbound.database.mappers

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.leaveday.adapters.outbound.person.toLeaveDayPerson
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.model.LeaveDay as LeaveDayEntity
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.model.LeaveDayType as LeaveDayTypeEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity

fun LeaveDayEntity.toDomain(): LeaveDay =
    mapper {
        internalId = it.id
        days = it.days?.toList()
        type = it.type.toDomain()
        status = it.status.toDomain()
        person = it.person.toDomain().toLeaveDayPerson()
    }

/** The entity to save for [this] leave day; [person] is the entity of the person it is of. */
fun LeaveDay.toEntity(person: PersonEntity): LeaveDayEntity =
    mapper {
        id = it.internalId
        days = it.days?.toMutableList()
        type = it.type.toEntity()
        status = it.status.toEntity()
        this.person = person
    }

fun LeaveDayTypeEntity.toDomain(): LeaveDayType =
    when (this) {
        LeaveDayTypeEntity.HOLIDAY -> LeaveDayType.HOLIDAY
        LeaveDayTypeEntity.PLUSDAY -> LeaveDayType.PLUSDAY
        LeaveDayTypeEntity.PAID_PARENTAL_LEAVE -> LeaveDayType.PAID_PARENTAL_LEAVE
        LeaveDayTypeEntity.UNPAID_PARENTAL_LEAVE -> LeaveDayType.UNPAID_PARENTAL_LEAVE
        LeaveDayTypeEntity.PAID_LEAVE -> LeaveDayType.PAID_LEAVE
    }

fun LeaveDayType.toEntity(): LeaveDayTypeEntity =
    when (this) {
        LeaveDayType.HOLIDAY -> LeaveDayTypeEntity.HOLIDAY
        LeaveDayType.PLUSDAY -> LeaveDayTypeEntity.PLUSDAY
        LeaveDayType.PAID_PARENTAL_LEAVE -> LeaveDayTypeEntity.PAID_PARENTAL_LEAVE
        LeaveDayType.UNPAID_PARENTAL_LEAVE -> LeaveDayTypeEntity.UNPAID_PARENTAL_LEAVE
        LeaveDayType.PAID_LEAVE -> LeaveDayTypeEntity.PAID_LEAVE
    }
