package community.flock.eco.workday.application.job.adapters.outbound.audit

import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.eco.workday.application.job.domain.ports.AuditPort
import org.springframework.stereotype.Component

// The job slice reports its changes to the domain service of the audit slice
@Component
class JobAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: Job?,
        new: Job?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "JOB", id = item.internalId.toString(), old = old, new = new)
    }
}
