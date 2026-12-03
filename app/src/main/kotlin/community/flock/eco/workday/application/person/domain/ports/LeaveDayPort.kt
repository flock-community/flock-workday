package community.flock.eco.workday.application.person.domain.ports

import community.flock.eco.workday.application.person.domain.model.ReportLeaveDay
import java.time.LocalDate
import java.util.UUID

/** The leave days of the leaveday slice, as the person report uses them. */
interface LeaveDayPort {
    /** The leave days that have at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<ReportLeaveDay>

    /** The leave days of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<ReportLeaveDay>
}
