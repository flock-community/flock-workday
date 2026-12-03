package community.flock.eco.workday.application.aggregation.adapters.outbound.leaveday

import community.flock.eco.workday.application.aggregation.domain.ports.LeaveDayPort
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The aggregation slice takes the leave days from the domain service of the leaveday slice
@Component
class AggregationLeaveDayAdapter(
    private val leaveDayService: LeaveDayService,
) : LeaveDayPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<LeaveDay> = leaveDayService.findAllActive(from, to)

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<LeaveDay> = leaveDayService.findAllActiveByPerson(from, to, personUuid)
}
