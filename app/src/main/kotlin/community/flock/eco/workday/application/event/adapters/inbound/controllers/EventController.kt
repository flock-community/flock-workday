package community.flock.eco.workday.application.event.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.DeleteEvent
import community.flock.eco.workday.api.endpoint.DeleteEventRating
import community.flock.eco.workday.api.endpoint.GetEventAll
import community.flock.eco.workday.api.endpoint.GetEventByCode
import community.flock.eco.workday.api.endpoint.GetEventRatings
import community.flock.eco.workday.api.endpoint.GetEventsByYear
import community.flock.eco.workday.api.endpoint.GetMissedHackDaysMe
import community.flock.eco.workday.api.endpoint.PostEvent
import community.flock.eco.workday.api.endpoint.PostEventRating
import community.flock.eco.workday.api.endpoint.PutEvent
import community.flock.eco.workday.api.endpoint.SubscribeToEvent
import community.flock.eco.workday.api.endpoint.UnsubscribeFromEvent
import community.flock.eco.workday.api.model.Error
import community.flock.eco.workday.api.model.MissedHackDay
import community.flock.eco.workday.application.common.domain.model.Direction
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.model.Sort
import community.flock.eco.workday.application.event.adapters.inbound.mappers.consume
import community.flock.eco.workday.application.event.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.event.adapters.inbound.mappers.produceProjection
import community.flock.eco.workday.application.event.authority.EventAuthority
import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventRating
import community.flock.eco.workday.application.event.domain.model.EventRatingForm
import community.flock.eco.workday.application.event.domain.model.HackDayAbsenceReason
import community.flock.eco.workday.application.event.domain.services.EventRatingService
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@RestController
class EventController(
    private val eventService: EventService,
    private val eventRatingService: EventRatingService,
    private val personService: PersonService,
    private val hackDayAbsenceService: HackDayAbsenceService,
) : GetEventAll.Handler,
    GetEventByCode.Handler,
    PostEvent.Handler,
    PutEvent.Handler,
    DeleteEvent.Handler,
    GetEventsByYear.Handler,
    SubscribeToEvent.Handler,
    UnsubscribeFromEvent.Handler,
    GetEventRatings.Handler,
    PostEventRating.Handler,
    DeleteEventRating.Handler,
    GetMissedHackDaysMe.Handler {
    private fun authentication(): Authentication =
        SecurityContextHolder.getContext().authentication
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)

    // SUBSCRIBE-only workers (the default employee authority set) may list events too:
    // redact() below strips everything a non-attendee may not see.
    @PreAuthorize("hasAnyAuthority('EventAuthority.READ', 'EventAuthority.SUBSCRIBE')")
    override suspend fun getEventAll(request: GetEventAll.Request): GetEventAll.Response<*> {
        val auth = authentication()
        val pageable = request.queries.toPageable()
        val page =
            request.queries.year
                ?.let { eventService.findAllByYear(it, pageable) }
                ?: eventService.findAll(pageable)
        val body =
            page.content.map { event ->
                if (!event.isAuthenticated(auth)) event.redact() else event
            }
        return GetEventAll.Response200(
            body = body.map { it.produce() },
            xTotal = page.totalElements.toInt(),
        )
    }

    @PreAuthorize("hasAuthority('EventAuthority.SUBSCRIBE')")
    override suspend fun getEventsByYear(request: GetEventsByYear.Request): GetEventsByYear.Response<*> {
        val year = request.queries.year ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "year is required")
        val me = personService.findByUserCode(authentication().name)
        val projections =
            eventService
                .findAllEventsOf(year)
                .sortedBy { it.from }
                .map { it.produceProjection(me) }
        return GetEventsByYear.Response200(projections)
    }

    override suspend fun getEventByCode(request: GetEventByCode.Request): GetEventByCode.Response<*> {
        val event =
            eventService
                .findByCode(request.path.code)
                ?.applyAuthentication(authentication())
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found")
        return GetEventByCode.Response200(event.produce())
    }

    @PreAuthorize("hasAuthority('EventAuthority.WRITE')")
    override suspend fun postEvent(request: PostEvent.Request): PostEvent.Response<*> {
        val created = eventService.create(request.body.consume())
        return PostEvent.Response200(created.produce())
    }

    @PreAuthorize("hasAuthority('EventAuthority.WRITE')")
    override suspend fun putEvent(request: PutEvent.Request): PutEvent.Response<*> {
        val updated = eventService.update(request.path.code, request.body.consume())
        return PutEvent.Response200(updated.produce())
    }

    @PreAuthorize("hasAuthority('EventAuthority.WRITE')")
    override suspend fun deleteEvent(request: DeleteEvent.Request): DeleteEvent.Response<*> {
        val auth = authentication()
        eventService
            .findByCode(request.path.code)
            ?.applyAuthentication(auth)
            ?.run { eventService.deleteByCode(this.code) }
        return DeleteEvent.Response204
    }

    override suspend fun subscribeToEvent(request: SubscribeToEvent.Request): SubscribeToEvent.Response<*> {
        // @PreAuthorize on overridden Wirespec handler methods is not picked
        // up reliably because the @PutMapping annotation lives on the
        // generated interface; check the SUBSCRIBE authority explicitly.
        authentication().requireAuthority(EventAuthority.SUBSCRIBE)
        val person = currentPerson()
        missedHackDay(request.path.eventCode, person)?.let { return SubscribeToEvent.Response409(it) }
        val event = eventService.subscribeToEvent(request.path.eventCode, person, request.body.hours)
        return SubscribeToEvent.Response200(event.produce())
    }

    override suspend fun unsubscribeFromEvent(request: UnsubscribeFromEvent.Request): UnsubscribeFromEvent.Response<*> {
        val auth = authentication().requireAuthority(EventAuthority.SUBSCRIBE)
        val person = currentPerson()
        eventService
            .findByCode(request.path.eventCode)
            ?.applyAuthentication(auth)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found")
        missedHackDay(request.path.eventCode, person)?.let { return UnsubscribeFromEvent.Response409(it) }
        val event = eventService.unsubscribeFromEvent(request.path.eventCode, person)
        return UnsubscribeFromEvent.Response200(event.produce())
    }

    override suspend fun getEventRatings(request: GetEventRatings.Request): GetEventRatings.Response<*> {
        val auth = authentication()
        val ratings =
            eventRatingService
                .findByEventCode(request.path.code)
                .filter { it.isAuthenticated(auth) }
                .sortedBy { it.person.lastname }
                .map { it.produce() }
        return GetEventRatings.Response200(ratings)
    }

    override suspend fun postEventRating(request: PostEventRating.Request): PostEventRating.Response<*> {
        val rating =
            eventRatingService.create(
                EventRatingForm(
                    eventCode = request.path.code,
                    personId =
                        request.body.personId?.let(UUID::fromString)
                            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "personId is required"),
                    rating = request.body.rating ?: 0,
                ),
            )
        return PostEventRating.Response200(rating.produce())
    }

    override suspend fun deleteEventRating(request: DeleteEventRating.Request): DeleteEventRating.Response<*> {
        eventRatingService.deleteByEventCodeAndPersonUuid(
            request.path.eventCode,
            UUID.fromString(request.path.personId),
        )
        return DeleteEventRating.Response204
    }

    override suspend fun getMissedHackDaysMe(request: GetMissedHackDaysMe.Request): GetMissedHackDaysMe.Response<*> {
        authentication().requireAuthority(EventAuthority.SUBSCRIBE)
        return GetMissedHackDaysMe.Response200(
            hackDayAbsenceService
                .findMissedHackDays(request.queries.year, currentPerson().uuid)
                .map { (eventCode, reason) -> MissedHackDay(eventCode = eventCode, reason = reason.name) },
        )
    }

    // A hack day missed through holiday or sickness counts against the budget, so its attendance is locked.
    private fun missedHackDay(
        eventCode: String,
        person: Person,
    ): Error? =
        eventService
            .findByCode(eventCode)
            ?.let { hackDayAbsenceService.missedHackDay(it, person.uuid) }
            ?.let {
                when (it) {
                    HackDayAbsenceReason.HOLIDAY -> Error("You were on holiday on this hack day, so it can't be changed")
                    HackDayAbsenceReason.SICK -> Error("You were sick on this hack day, so it can't be changed")
                }
            }

    private fun currentPerson(): Person =
        personService.findByUserCode(authentication().name)
            ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "User is not linked to person")

    private fun Event.redact(): Event =
        copy(
            description = "N/A - $description",
            costs = 0.00,
            days = null,
            eventDays = emptyList(),
        )

    private fun GetEventAll.Queries.toPageable(): Pageable {
        val oldestFirst = listOf(Sort("from", Direction.ASC), Sort("id", Direction.ASC))
        return Pageable(page ?: 0, size ?: 10, oldestFirst)
    }

    private fun Authentication.isAdmin(): Boolean =
        this.authorities
            .map { it.authority }
            .contains(EventAuthority.ADMIN.toName())

    private fun Authentication.requireAuthority(authority: EventAuthority): Authentication =
        also {
            val granted = it.authorities.map { granted -> granted.authority }
            if (authority.toName() !in granted) {
                throw ResponseStatusException(HttpStatus.FORBIDDEN, "Missing authority: ${authority.toName()}")
            }
        }

    private fun Event.isAuthenticated(authentication: Authentication?): Boolean =
        authentication?.isAdmin() == true || persons.any { it.isUser(authentication?.name) }

    private fun Event.applyAuthentication(authentication: Authentication?): Event =
        apply {
            if (!isAuthenticated(authentication)) {
                throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "User has not access to event")
            }
        }

    private fun EventRating.isAuthenticated(authentication: Authentication?): Boolean =
        authentication?.isAdmin() == true || person.isUser(authentication?.name)
}
