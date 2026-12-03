package community.flock.eco.workday.application.aggregation.domain.ports

import community.flock.eco.workday.application.aggregation.domain.model.Assignment
import java.time.LocalDate
import java.util.UUID

/** The assignments of the assignment slice, as the aggregation slice uses them. */
interface AssignmentPort {
    /** The assignments that have at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Assignment>

    /** The assignments of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Assignment>
}
