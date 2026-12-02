package community.flock.eco.workday.application.todo.adapters.outbound.sickday

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.sickday.domain.services.SickDayService
import community.flock.eco.workday.application.todo.domain.ports.SickDayPort
import org.springframework.stereotype.Component

// The todo slice takes the sick days from the domain service of the sickday slice
@Component
class TodoSickDayAdapter(
    private val sickDayService: SickDayService,
) : SickDayPort {
    override fun findAllByStatus(status: ApprovalStatus): List<SickDay> = sickDayService.findAllByStatus(status)
}
