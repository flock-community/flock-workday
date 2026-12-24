package community.flock.eco.workday.application.assignment.adapters.outbound.audit

import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.assignment.domain.ports.AuditPort
import community.flock.eco.workday.application.audit.domain.services.AuditService
import org.springframework.stereotype.Component

// The assignment slice reports its changes to the domain service of the audit slice
@Component
class AssignmentAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: Assignment?,
        new: Assignment?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "ASSIGNMENT", id = item.internalId.toString(), old = old, new = new)
    }
}
