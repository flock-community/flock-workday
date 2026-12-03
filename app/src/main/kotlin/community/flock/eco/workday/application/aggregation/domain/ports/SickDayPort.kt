package community.flock.eco.workday.application.aggregation.domain.ports

import community.flock.eco.workday.application.aggregation.domain.model.SickDay
import java.time.LocalDate
import java.util.UUID

/** The sick days of the sickday slice, as the aggregation slice uses them. */
interface SickDayPort {
    /** The sick days that have at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<SickDay>

    /** The sick days of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<SickDay>
}
