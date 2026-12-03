package community.flock.eco.workday.application.aggregation.adapters.outbound.leaveday

import community.flock.eco.workday.application.aggregation.domain.model.LeaveDay
import community.flock.eco.workday.application.aggregation.domain.model.LeaveDayType
import community.flock.eco.workday.application.aggregation.domain.model.Person
import community.flock.eco.workday.application.aggregation.domain.ports.LeaveDayPort
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay as LeaveDayModel
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType as LeaveDayTypeModel

// The aggregation slice takes the leave days from the domain service of the leaveday slice
@Component
class AggregationLeaveDayAdapter(
    private val leaveDayService: LeaveDayService,
) : LeaveDayPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<LeaveDay> = leaveDayService.findAllActive(from, to).map { it.toSource() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<LeaveDay> = leaveDayService.findAllActiveByPerson(from, to, personUuid).map { it.toSource() }

    private fun LeaveDayModel.toSource(): LeaveDay =
        LeaveDay(
            code = code,
            from = from,
            to = to,
            hours = hours,
            days = days,
            type =
                when (type) {
                    LeaveDayTypeModel.HOLIDAY -> LeaveDayType.HOLIDAY
                    LeaveDayTypeModel.PLUSDAY -> LeaveDayType.PLUSDAY
                    LeaveDayTypeModel.PAID_PARENTAL_LEAVE -> LeaveDayType.PAID_PARENTAL_LEAVE
                    LeaveDayTypeModel.UNPAID_PARENTAL_LEAVE -> LeaveDayType.UNPAID_PARENTAL_LEAVE
                    LeaveDayTypeModel.PAID_LEAVE -> LeaveDayType.PAID_LEAVE
                },
            status = status,
            person = Person(person.internalId, person.uuid, person.firstname, person.lastname, person.active),
        )
}
