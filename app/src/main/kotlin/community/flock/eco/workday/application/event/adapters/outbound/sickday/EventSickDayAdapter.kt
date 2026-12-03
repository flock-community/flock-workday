package community.flock.eco.workday.application.event.adapters.outbound.sickday

import community.flock.eco.workday.application.event.domain.model.EventSickDay
import community.flock.eco.workday.application.event.domain.ports.SickDayPort
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.sickday.domain.services.SickDayService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The event slice takes the sick days from the domain service of the sickday slice
@Component
class EventSickDayAdapter(
    private val sickDayService: SickDayService,
) : SickDayPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<EventSickDay> = sickDayService.findAllActive(from, to).map { it.toEventSickDay() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<EventSickDay> = sickDayService.findAllActiveByPerson(from, to, personUuid).map { it.toEventSickDay() }

    private fun SickDay.toEventSickDay() = EventSickDay(person?.uuid, status, from, to, hours, days)
}
