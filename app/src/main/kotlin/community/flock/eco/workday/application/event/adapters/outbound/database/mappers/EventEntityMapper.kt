package community.flock.eco.workday.application.event.adapters.outbound.database.mappers

import community.flock.eco.workday.application.event.domain.model.BudgetCategory
import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventDay
import community.flock.eco.workday.application.event.domain.model.EventPerson
import community.flock.eco.workday.application.event.domain.model.EventRating
import community.flock.eco.workday.application.event.domain.model.EventType
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.event.adapters.outbound.database.model.BudgetCategory as BudgetCategoryEntity
import community.flock.eco.workday.application.event.adapters.outbound.database.model.Event as EventEntity
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventDay as EventDayEntity
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventRating as EventRatingEntity
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventType as EventTypeEntity

/** The domain event of [this] entity; [personOf] gives the person of a person id of an attendance. */
fun EventEntity.toDomain(personOf: (Long) -> EventPerson): Event =
    mapper {
        internalId = it.id
        days = it.days?.toList()
        type = it.type.toDomain()
        eventDays = it.eventDays.map { eventDay -> eventDay.toDomain(personOf(eventDay.personId)) }
    }

/** The domain attendance of [this] entity; [person] is the person its person id refers to. */
fun EventDayEntity.toDomain(person: EventPerson): EventDay =
    mapper {
        internalId = it.id
        days = it.days?.toList()
        budgetCategory = it.budgetCategory?.toDomain()
        this.person = person
    }

/** The domain rating of [this] entity; [person] is the person its person id refers to. */
fun EventRatingEntity.toDomain(person: EventPerson): EventRating =
    EventRating(
        eventCode = event.code,
        person = person,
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

/** The entity to save for [this] attendance at [event]. */
fun EventDay.toEntity(event: EventEntity): EventDayEntity =
    EventDayEntity(
        id = internalId,
        code = code,
        from = from,
        to = to,
        hours = hours,
        days = days?.toMutableList(),
        cost = cost,
        budgetCategory = budgetCategory?.toEntity(),
        personId = person.internalId,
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
