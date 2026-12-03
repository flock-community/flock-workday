package community.flock.eco.workday.application.person.adapters.outbound.leaveday

import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import community.flock.eco.workday.application.person.domain.model.ReportLeaveDay
import community.flock.eco.workday.application.person.domain.model.ReportLeaveType
import community.flock.eco.workday.application.person.domain.model.ReportPerson
import community.flock.eco.workday.application.person.domain.ports.LeaveDayPort
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The person slice takes the leave days from the domain service of the leaveday slice
@Component
class PersonLeaveDayAdapter(
    private val leaveDayService: LeaveDayService,
) : LeaveDayPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<ReportLeaveDay> = leaveDayService.findAllActive(from, to).map { it.toReportLeaveDay() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<ReportLeaveDay> = leaveDayService.findAllActiveByPerson(from, to, personUuid).map { it.toReportLeaveDay() }

    private fun LeaveDay.toReportLeaveDay(): ReportLeaveDay =
        ReportLeaveDay(
            person = person.let { ReportPerson(it.uuid, it.firstname, it.lastname, it.active) },
            type =
                when (type) {
                    LeaveDayType.HOLIDAY -> ReportLeaveType.HOLIDAY
                    LeaveDayType.PLUSDAY -> ReportLeaveType.PLUSDAY
                    LeaveDayType.PAID_PARENTAL_LEAVE -> ReportLeaveType.PAID_PARENTAL_LEAVE
                    LeaveDayType.UNPAID_PARENTAL_LEAVE -> ReportLeaveType.UNPAID_PARENTAL_LEAVE
                    LeaveDayType.PAID_LEAVE -> ReportLeaveType.PAID_LEAVE
                },
            status = status,
            from = from,
            to = to,
            hours = hours,
            days = days,
        )
}
