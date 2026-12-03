package community.flock.eco.workday.application.budget.domain.ports

import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.HackDayAbsence
import java.time.LocalDate
import java.util.UUID

/** The event attendances and missed hack days of the event slice, as the budget slice uses them. */
interface EventPort {
    /** The events the person with [personUuid] attends that have at least one day between [from] and [to]. */
    fun findAllAttendedByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Event>

    /** The hack days the person with [personId] missed in [year] because of holiday or sickness. */
    fun findAllByYearAndPerson(
        year: Int,
        personId: UUID,
    ): List<HackDayAbsence>
}
