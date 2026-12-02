package community.flock.eco.workday.application.event.service

import community.flock.eco.workday.application.event.adapters.outbound.database.EventDayRepository
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventDay
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

/**
 * Looks up the JPA entities of the days people attend events, for slices that work on entities and do
 * not have an isolated domain yet. Slices with an isolated domain use the domain EventService.
 */
@Component
class EventEntityFinder(
    private val eventDayRepository: EventDayRepository,
) {
    fun findAllActiveDays(
        from: LocalDate,
        to: LocalDate,
    ): List<EventDay> = eventDayRepository.findAllActive(from, to)

    fun findAllActiveDaysByPerson(
        from: LocalDate,
        to: LocalDate,
        personCode: UUID,
    ): List<EventDay> = eventDayRepository.findAllActiveByPerson(from, to, personCode)
}
