package community.flock.eco.workday.application.person.domain.ports

import community.flock.eco.workday.application.person.domain.model.ReportSickDay
import java.time.LocalDate
import java.util.UUID

/** The sick days of the sickday slice, as the person report uses them. */
interface SickDayPort {
    /** The sick days that have at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<ReportSickDay>

    /** The sick days of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<ReportSickDay>
}
