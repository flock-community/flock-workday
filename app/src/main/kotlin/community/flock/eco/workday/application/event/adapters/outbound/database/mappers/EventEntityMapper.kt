package community.flock.eco.workday.application.event.adapters.outbound.database.mappers

import community.flock.eco.workday.application.event.adapters.outbound.person.toEventPerson
import community.flock.eco.workday.application.event.domain.model.BudgetCategory
import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventDay
import community.flock.eco.workday.application.event.domain.model.EventRating
import community.flock.eco.workday.application.event.domain.model.EventType
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.event.adapters.outbound.database.model.BudgetCategory as BudgetCategoryEntity
import community.flock.eco.workday.application.event.adapters.outbound.database.model.Event as EventEntity
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventDay as EventDayEntity
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventRating as EventRatingEntity
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventType as EventTypeEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity

fun EventEntity.toDomain(): Event =
    mapper {
        internalId = it.id
        days = it.days?.toList()
        type = it.type.toDomain()
        eventDays = it.eventDays.map { eventDay -> eventDay.toDomain() }
    }

fun EventDayEntity.toDomain(): EventDay =
    mapper {
        internalId = it.id
        days = it.days?.toList()
        budgetCategory = it.budgetCategory?.toDomain()
        person = it.person.toDomain().toEventPerson()
    }

fun EventRatingEntity.toDomain(): EventRating =
    EventRating(
        eventCode = event.code,
        person = person.toDomain().toEventPerson(),
        rating = rating,
    )

/** The entity to save for [this] event, without its attendances: those are saved on their own. */
fun Event.toEntity(): EventEntity =
    EventEntity(
        id = internalId,
        code = code,
        description = description,
        from = from,
        to = to,
        hours = hours,
        days = days?.toMutableList(),
        costs = costs,
        type = type.toEntity(),
    )

/** The entity to save for [this] attendance of [person] at [event]. */
fun EventDay.toEntity(
    person: PersonEntity,
    event: EventEntity,
): EventDayEntity =
    EventDayEntity(
        id = internalId,
        code = code,
        from = from,
        to = to,
        hours = hours,
        days = days?.toMutableList(),
        cost = cost,
        budgetCategory = budgetCategory?.toEntity(),
        person = person,
        event = event,
    )

fun EventTypeEntity.toDomain(): EventType =
    when (this) {
        EventTypeEntity.FLOCK_HACK_DAY -> EventType.FLOCK_HACK_DAY
        EventTypeEntity.FLOCK_COMMUNITY_DAY -> EventType.FLOCK_COMMUNITY_DAY
        EventTypeEntity.CONFERENCE -> EventType.CONFERENCE
        EventTypeEntity.GENERAL_EVENT -> EventType.GENERAL_EVENT
        EventTypeEntity.PERIODIC_REVIEW -> EventType.PERIODIC_REVIEW
    }

fun EventType.toEntity(): EventTypeEntity =
    when (this) {
        EventType.FLOCK_HACK_DAY -> EventTypeEntity.FLOCK_HACK_DAY
        EventType.FLOCK_COMMUNITY_DAY -> EventTypeEntity.FLOCK_COMMUNITY_DAY
        EventType.CONFERENCE -> EventTypeEntity.CONFERENCE
        EventType.GENERAL_EVENT -> EventTypeEntity.GENERAL_EVENT
        EventType.PERIODIC_REVIEW -> EventTypeEntity.PERIODIC_REVIEW
    }

fun BudgetCategoryEntity.toDomain(): BudgetCategory =
    when (this) {
        BudgetCategoryEntity.HACK -> BudgetCategory.HACK
        BudgetCategoryEntity.TRAINING -> BudgetCategory.TRAINING
    }

fun BudgetCategory.toEntity(): BudgetCategoryEntity =
    when (this) {
        BudgetCategory.HACK -> BudgetCategoryEntity.HACK
        BudgetCategory.TRAINING -> BudgetCategoryEntity.TRAINING
    }
