package community.flock.eco.workday.application.cv.adapters.outbound.audit

import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.cv.domain.model.Cv
import community.flock.eco.workday.application.cv.domain.ports.AuditPort
import org.springframework.stereotype.Component

// The cv slice reports its changes to the domain service of the audit slice
@Component
class CvAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: Cv?,
        new: Cv?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "CV", id = item.internalId.toString(), old = old, new = new)
    }
}
