package community.flock.eco.workday.application.person.domain.ports

import community.flock.eco.workday.application.person.domain.model.ReportAttendance
import java.time.LocalDate
import java.util.UUID

/** The event attendances of the event slice, as the person report uses them. */
interface EventPort {
    /** The event attendances that have at least one day between [from] and [to]. */
    fun findAllActiveAttendances(
        from: LocalDate,
        to: LocalDate,
    ): List<ReportAttendance>

    /** The event attendances of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveAttendancesByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<ReportAttendance>
}
