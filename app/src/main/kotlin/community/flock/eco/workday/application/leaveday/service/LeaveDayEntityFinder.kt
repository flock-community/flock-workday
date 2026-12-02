package community.flock.eco.workday.application.leaveday.service

import community.flock.eco.workday.application.common.domain.Status
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.LeaveDayRepository
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.model.LeaveDay
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.model.LeaveDayType
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

/**
 * Looks up the JPA entities of leave days, for slices that work on entities and do not have an
 * isolated domain yet. Slices with an isolated domain use the domain LeaveDayService.
 */
@Component
class LeaveDayEntityFinder(
    private val leaveDayRepository: LeaveDayRepository,
) {
    fun findAllByStatus(status: Status): Iterable<LeaveDay> = leaveDayRepository.findAllByStatus(status)

    fun findAllByStatusInAndType(
        statuses: Collection<Status>,
        type: LeaveDayType,
    ): Iterable<LeaveDay> = leaveDayRepository.findAllByStatusInAndType(statuses, type)

    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): Iterable<LeaveDay> = leaveDayRepository.findAllActive(from, to).toSet()

    /**
     * Return all leave days that have at least one day in the date range specified by "from" and "to".
     *
     * The result could include leave days that also contain days that do not fall within that range.
     * You can filter these out using [community.flock.eco.workday.application.common.model.Day.hoursPerDayInPeriod].
     */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personCode: UUID,
    ): Iterable<LeaveDay> = leaveDayRepository.findAllActiveByPerson(from, to, personCode).toSet()
}
