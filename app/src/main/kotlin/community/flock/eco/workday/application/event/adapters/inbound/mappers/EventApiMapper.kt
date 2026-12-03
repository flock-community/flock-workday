package community.flock.eco.workday.application.event.adapters.inbound.mappers

import community.flock.eco.workday.application.event.domain.model.BudgetCategory
import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventDay
import community.flock.eco.workday.application.event.domain.model.EventDayInput
import community.flock.eco.workday.application.event.domain.model.EventForm
import community.flock.eco.workday.application.event.domain.model.EventPerson
import community.flock.eco.workday.application.event.domain.model.EventRating
import community.flock.eco.workday.application.event.domain.model.EventType
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.api.model.BudgetCategory as BudgetCategoryApi
import community.flock.eco.workday.api.model.Event as EventApi
import community.flock.eco.workday.api.model.EventDay as EventDayApi
import community.flock.eco.workday.api.model.EventDayForm as EventDayFormApi
import community.flock.eco.workday.api.model.EventForm as EventFormApi
import community.flock.eco.workday.api.model.EventFormType as EventFormTypeApi
import community.flock.eco.workday.api.model.EventProjection as EventProjectionApi
import community.flock.eco.workday.api.model.EventProjectionType as EventProjectionTypeApi
import community.flock.eco.workday.api.model.EventRating as EventRatingApi
import community.flock.eco.workday.api.model.EventType as EventTypeApi
import community.flock.eco.workday.api.model.Person as PersonApi
import community.flock.eco.workday.api.model.PersonProjection as PersonProjectionApi

fun EventFormApi.consume(): EventForm =
    EventForm(
        description = description ?: "",
        from = from?.let(LocalDate::parse) ?: error("from is required"),
        to = to?.let(LocalDate::parse) ?: error("to is required"),
        hours = hours ?: 0.0,
        days = days ?: emptyList(),
        costs = costs ?: 0.0,
        personIds = personIds?.map(UUID::fromString) ?: emptyList(),
        participants = participants?.mapNotNull { it.consume() } ?: emptyList(),
        type = type?.consume() ?: EventType.GENERAL_EVENT,
    )

/** A participant without a person is left out. */
private fun EventDayFormApi.consume(): EventDayInput? {
    val personId = personId?.let(UUID::fromString) ?: return null
    return EventDayInput(
        personId = personId,
        hours = hours ?: 0.0,
        cost = cost?.let { BigDecimal.valueOf(it) },
        days = days,
        budgetCategory = budgetCategory?.consume(),
    )
}

fun Event.produce(): EventApi =
    EventApi(
        id = internalId,
        code = code,
        description = description,
        from = from.toString(),
        to = to.toString(),
        hours = hours,
        costs = costs,
        type = type.produce(),
        days = days,
        persons = persons.map { it.produce() },
        eventDays = eventDays.map { it.produce(this) },
    )

private fun EventDay.produce(event: Event): EventDayApi =
    EventDayApi(
        personId = person.uuid.toString(),
        hours = hours,
        cost = cost?.toDouble(),
        days = days,
        budgetCategory = (budgetCategory ?: event.budgetCategory)?.produce(),
    )

fun EventRating.produce(): EventRatingApi =
    EventRatingApi(
        person = person.produce(),
        rating = rating,
    )

/** The event as someone who may sign up sees it; [me] is that person, who sees their own hours when signed up. */
fun Event.produceProjection(me: EventPerson?): EventProjectionApi =
    EventProjectionApi(
        type = type.produceProjection(),
        from = from.toString(),
        to = to.toString(),
        code = code,
        description = description,
        persons = persons.map { it.produceProjection() },
        hours = eventDays.firstOrNull { it.person.uuid == me?.uuid }?.hours ?: hours,
    )

private fun EventPerson.produceProjection(): PersonProjectionApi =
    PersonProjectionApi(
        uuid = uuid.toString(),
        firstname = firstname,
        lastname = lastname,
        email = email,
    )

// A person at an event is shown without address, user and photo
private fun EventPerson.produce(): PersonApi =
    PersonApi(
        id = internalId,
        uuid = uuid.toString(),
        firstname = firstname,
        lastname = lastname,
        email = email,
        position = position,
        number = number,
        birthdate = birthdate?.toString(),
        joinDate = joinDate?.toString(),
        active = active,
        lastActiveAt = lastActiveAt?.toString(),
        reminders = reminders,
        receiveEmail = receiveEmail,
        shoeSize = shoeSize,
        shirtSize = shirtSize,
        googleDriveId = googleDriveId,
        address = null,
        user = null,
        fullName = "$firstname $lastname",
        photo = null,
    )

private fun BudgetCategory.produce(): BudgetCategoryApi =
    when (this) {
        BudgetCategory.HACK -> BudgetCategoryApi.HACK
        BudgetCategory.TRAINING -> BudgetCategoryApi.TRAINING
    }

private fun BudgetCategoryApi.consume(): BudgetCategory =
    when (this) {
        BudgetCategoryApi.HACK -> BudgetCategory.HACK
        BudgetCategoryApi.TRAINING -> BudgetCategory.TRAINING
    }

private fun EventType.produce(): EventTypeApi =
    when (this) {
        EventType.FLOCK_HACK_DAY -> EventTypeApi.FLOCK_HACK_DAY
        EventType.FLOCK_COMMUNITY_DAY -> EventTypeApi.FLOCK_COMMUNITY_DAY
        EventType.CONFERENCE -> EventTypeApi.CONFERENCE
        EventType.GENERAL_EVENT -> EventTypeApi.GENERAL_EVENT
        EventType.PERIODIC_REVIEW -> EventTypeApi.PERIODIC_REVIEW
    }

private fun EventType.produceProjection(): EventProjectionTypeApi =
    when (this) {
        EventType.FLOCK_HACK_DAY -> EventProjectionTypeApi.FLOCK_HACK_DAY
        EventType.FLOCK_COMMUNITY_DAY -> EventProjectionTypeApi.FLOCK_COMMUNITY_DAY
        EventType.CONFERENCE -> EventProjectionTypeApi.CONFERENCE
        EventType.GENERAL_EVENT -> EventProjectionTypeApi.GENERAL_EVENT
        EventType.PERIODIC_REVIEW -> EventProjectionTypeApi.PERIODIC_REVIEW
    }

private fun EventFormTypeApi.consume(): EventType =
    when (this) {
        EventFormTypeApi.FLOCK_HACK_DAY -> EventType.FLOCK_HACK_DAY
        EventFormTypeApi.FLOCK_COMMUNITY_DAY -> EventType.FLOCK_COMMUNITY_DAY
        EventFormTypeApi.CONFERENCE -> EventType.CONFERENCE
        EventFormTypeApi.GENERAL_EVENT -> EventType.GENERAL_EVENT
        EventFormTypeApi.PERIODIC_REVIEW -> EventType.PERIODIC_REVIEW
    }
