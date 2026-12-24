package community.flock.eco.workday.application.aggregation.domain.ports

import community.flock.eco.workday.application.aggregation.domain.model.UnassignedHours
import java.time.LocalDate
import java.util.UUID

/** The unassigned hours of the unassignedhours slice, as the aggregation slice uses them. */
interface UnassignedHoursPort {
    /** The unassigned hours that have at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<UnassignedHours>

    /** The unassigned hours of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<UnassignedHours>
}
