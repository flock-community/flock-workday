package community.flock.eco.workday.application.budget.domain.ports

import community.flock.eco.workday.application.budget.domain.model.BudgetAttendance
import community.flock.eco.workday.application.budget.domain.model.MissedHackDay
import java.time.LocalDate
import java.util.UUID

/** The event attendances and missed hack days of the event slice, as the budget slice uses them. */
interface EventPort {
    /**
     * The attendances of the person with [personUuid] at the events that have at least one day
     * between [from] and [to].
     */
    fun findAllAttendancesOfPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<BudgetAttendance>

    /** The hack days the person with [personId] missed in [year] because of holiday or sickness. */
    fun findAllMissedHackDays(
        year: Int,
        personId: UUID,
    ): List<MissedHackDay>
}
