package community.flock.eco.workday.application.workday.adapters.outbound.audit

import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.ports.AuditPort
import org.springframework.stereotype.Component

// The workday slice reports its changes to the domain service of the audit slice
@Component
class WorkDayAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: WorkDay?,
        new: WorkDay?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "WORK_DAY", id = item.internalId.toString(), old = old, new = new)
    }
}
