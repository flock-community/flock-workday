package community.flock.eco.workday.application.aggregation.domain.ports

import community.flock.eco.workday.application.aggregation.domain.model.WorkDay
import java.time.LocalDate
import java.util.UUID

/** The work days of the workday slice, as the aggregation slice uses them. */
interface WorkDayPort {
    /** The work days that have at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<WorkDay>

    /** The work days of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<WorkDay>
}
