package community.flock.eco.workday.application.leaveday.adapters.outbound.audit

import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.ports.AuditPort
import org.springframework.stereotype.Component

// The leaveday slice reports its changes to the domain service of the audit slice
@Component
class LeaveDayAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: LeaveDay?,
        new: LeaveDay?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "LEAVE_DAY", id = item.internalId.toString(), old = old, new = new)
    }
}
