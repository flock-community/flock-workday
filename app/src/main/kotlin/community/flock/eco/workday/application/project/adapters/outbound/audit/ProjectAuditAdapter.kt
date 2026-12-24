package community.flock.eco.workday.application.project.adapters.outbound.audit

import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.project.domain.model.Project
import community.flock.eco.workday.application.project.domain.ports.AuditPort
import org.springframework.stereotype.Component

// The project slice reports its changes to the domain service of the audit slice
@Component
class ProjectAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: Project?,
        new: Project?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "PROJECT", id = item.internalId.toString(), old = old, new = new)
    }
}
