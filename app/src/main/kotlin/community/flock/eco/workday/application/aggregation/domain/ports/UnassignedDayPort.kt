package community.flock.eco.workday.application.aggregation.domain.ports

import community.flock.eco.workday.application.aggregation.domain.model.UnassignedDay
import java.time.LocalDate
import java.util.UUID

/** The unassigned days of the unassignedday slice, as the aggregation slice uses them. */
interface UnassignedDayPort {
    /** The unassigned days that have at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<UnassignedDay>

    /** The unassigned days of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<UnassignedDay>
}
