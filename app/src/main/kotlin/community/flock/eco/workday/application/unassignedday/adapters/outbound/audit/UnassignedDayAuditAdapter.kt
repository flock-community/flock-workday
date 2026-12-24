package community.flock.eco.workday.application.unassignedday.adapters.outbound.audit

import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDay
import community.flock.eco.workday.application.unassignedday.domain.ports.AuditPort
import org.springframework.stereotype.Component

// The unassignedday slice reports its changes to the domain service of the audit slice
@Component
class UnassignedDayAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: UnassignedDay?,
        new: UnassignedDay?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "UNASSIGNED_DAY", id = item.internalId.toString(), old = old, new = new)
    }
}
