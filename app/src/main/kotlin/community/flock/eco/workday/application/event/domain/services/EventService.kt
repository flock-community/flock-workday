package community.flock.eco.workday.application.event.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.event.domain.model.AbsenceChanged
import community.flock.eco.workday.application.event.domain.model.BudgetCategory
import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventAttendance
import community.flock.eco.workday.application.event.domain.model.EventDay
import community.flock.eco.workday.application.event.domain.model.EventDayInput
import community.flock.eco.workday.application.event.domain.model.EventForm
import community.flock.eco.workday.application.event.domain.model.EventPerson
import community.flock.eco.workday.application.event.domain.model.EventType
import community.flock.eco.workday.application.event.domain.model.splitEvenly
import community.flock.eco.workday.application.event.domain.ports.EventPersistencePort
import community.flock.eco.workday.application.event.domain.ports.PersonPort
import java.math.RoundingMode
import java.time.LocalDate
import java.util.UUID

/**
 * Events and who attends them. An update of a code that does not exist saves the form as a new
 * event, as it always has.
 */
class EventService(
    private val eventRepository: EventPersistencePort,
    private val personPort: PersonPort,
    private val applicationEventPublisher: ApplicationEventPublisherPort,
) {
    fun findAll(pageable: Pageable): Page<Event> = eventRepository.findAll(pageable)

    fun findByCode(code: String): Event? = eventRepository.findByCode(code)

    /** The person whose user has [userCode], if there is one. */
    fun findPersonByUserCode(userCode: String): EventPerson? = personPort.findByUserCode(userCode)

    fun findAllEventsOf(year: Int): List<Event> =
        eventRepository.findAllByFromBetween(
            from = LocalDate.of(year, 1, 1),
            to = LocalDate.of(year, 12, 31),
        )

    fun findAllByYear(
        year: Int,
        pageable: Pageable,
    ): Page<Event> =
        eventRepository.findAllByFromBetween(
            from = LocalDate.of(year, 1, 1),
            to = LocalDate.of(year, 12, 31),
            pageable = pageable,
        )

    fun create(form: EventForm): Event =
        form
            .validate()
            .consume()

    // The event is looked up before the form is checked, as it always was
    fun update(
        code: String,
        form: EventForm,
    ): Event {
        val existing = eventRepository.findByCode(code)
        return form
            .validate()
            .consume(existing)
    }

    /** Signs [person] up for the event, for [hours] hours or else the hours of the event; someone who is signed up already only gets other hours. */
    fun subscribeToEvent(
        eventCode: String,
        person: EventPerson,
        hours: Double? = null,
    ): Event {
        val event = eventRepository.findByCode(eventCode) ?: error("Cannot subscribe to Event: $eventCode")
        val existing = event.eventDays.firstOrNull { it.person.uuid == person.uuid }
        return when {
            existing == null ->
                event
                    .copy(eventDays = event.eventDays + event.eventDayFor(person, hours = hours ?: event.hours))
                    .rebalanceCosts()
                    .let(eventRepository::saveEventDays)
            hours != null && hours != existing.hours ->
                event
                    .copy(eventDays = event.eventDays.map { if (it === existing) it.copy(hours = hours) else it })
                    .let(eventRepository::saveEventDays)
            else -> event
        }
    }

    fun unsubscribeFromEvent(
        eventCode: String,
        person: EventPerson,
    ): Event {
        val event = eventRepository.findByCode(eventCode) ?: error("Cannot unsubscribe from Event: $eventCode")
        return event
            .copy(eventDays = event.eventDays.filter { it.person.uuid != person.uuid })
            .rebalanceCosts()
            .let(eventRepository::saveEventDays)
    }

    fun deleteByCode(code: String) = eventRepository.deleteByCode(code)

    private fun EventForm.periodicReviewDescription() =
        personPort
            .findByPersonCodeIdIn(personIds)
            .joinToString(", ", prefix = "Periodic review ") { "${it.firstname} ${it.lastname}" }

    private fun EventForm.consume(existing: Event? = null): Event {
        val event =
            Event(
                internalId = existing?.internalId ?: 0L,
                code = existing?.code ?: UUID.randomUUID().toString(),
                description = if (type == EventType.PERIODIC_REVIEW) periodicReviewDescription() else description,
                from = from,
                to = to,
                hours = hours,
                days = days.toList(),
                costs = costs,
                type = type,
                eventDays = emptyList(),
            )
        val eventDays =
            if (participants.isNotEmpty()) {
                event.eventDaysFromParticipants(participants)
            } else {
                event.eventDaysFromTemplate(personPort.findByPersonCodeIdIn(personIds), existing)
            }
        val saved = eventRepository.save(event.copy(eventDays = eventDays))
        if (saved.type != EventType.FLOCK_HACK_DAY) return saved
        // Participants an admin adds may be on holiday or sick that day; their hours can't count twice.
        saved.persons.forEach { applicationEventPublisher.publishEvent(AbsenceChanged(it.uuid, saved.from, saved.to)) }
        return eventRepository.findByCode(saved.code) ?: saved
    }

    // Cost shares arrive already balanced from the admin modal; persist verbatim (cents only).
    // A person may appear once per budget category; HACK rows are hours-only, so money is dropped.
    private fun Event.eventDaysFromParticipants(participants: List<EventDayInput>): List<EventDay> {
        val personsById =
            personPort
                .findByPersonCodeIdIn(participants.map { it.personId }.distinct())
                .associateBy { it.uuid }
        return participants.mapNotNull { participant ->
            val person = personsById[participant.personId] ?: return@mapNotNull null
            val category = participant.budgetCategory ?: budgetCategory
            val cost = if (category == BudgetCategory.HACK) null else participant.cost?.setScale(2, RoundingMode.HALF_UP)
            eventDayFor(
                person = person,
                cost = cost,
                hours = participant.hours,
                days = participant.days ?: days,
                budgetCategory = participant.budgetCategory,
            )
        }
    }

    // Override detected by hours diverging from the previous default, not by membership: the
    // dialog round-trips every attendee into personIds, so a self-subscriber is otherwise
    // indistinguishable from an admin-added participant.
    private fun Event.eventDaysFromTemplate(
        persons: List<EventPerson>,
        previous: Event?,
    ): List<EventDay> {
        val overriddenHours =
            previous
                ?.eventDays
                .orEmpty()
                .filter { it.hours != previous?.hours }
                .associate { it.person.uuid to it.hours }
        val costShares = splitEvenly(costs.toBigDecimal(), persons.size)
        return persons.mapIndexed { index, person ->
            eventDayFor(person, costShares[index], hours = overriddenHours[person.uuid] ?: hours)
        }
    }

    /** The events the person with [personUuid] attends that have at least one day between [from] and [to]. */
    fun findAllAttendedByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Event> = eventRepository.findAllAttendedByPerson(from, to, personUuid)

    /** The attendances, each with its event, of the events that have at least one day between [from] and [to]. */
    fun findAllActiveAttendances(
        from: LocalDate,
        to: LocalDate,
    ): List<EventAttendance> = eventRepository.findAllActiveAttendances(from, to)

    /** Those of the attendances between [from] and [to] of the person with [personUuid]. */
    fun findAllActiveAttendancesByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<EventAttendance> = eventRepository.findAllActiveAttendancesByPerson(from, to, personUuid)
}
