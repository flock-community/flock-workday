package community.flock.eco.workday.application.event.adapters.outbound.leaveday

import community.flock.eco.workday.application.event.domain.model.EventLeaveDay
import community.flock.eco.workday.application.event.domain.ports.LeaveDayPort
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The event slice takes the leave days from the domain service of the leaveday slice
@Component
class EventLeaveDayAdapter(
    private val leaveDayService: LeaveDayService,
) : LeaveDayPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<EventLeaveDay> = leaveDayService.findAllActive(from, to).map { it.toEventLeaveDay() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<EventLeaveDay> = leaveDayService.findAllActiveByPerson(from, to, personUuid).map { it.toEventLeaveDay() }

    private fun LeaveDay.toEventLeaveDay() = EventLeaveDay(person.uuid, type == LeaveDayType.HOLIDAY, status, from, to, hours, days)
}
