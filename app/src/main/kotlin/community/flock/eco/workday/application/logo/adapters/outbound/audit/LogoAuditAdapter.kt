package community.flock.eco.workday.application.logo.adapters.outbound.audit

import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.logo.domain.model.Logo
import community.flock.eco.workday.application.logo.domain.ports.AuditPort
import org.springframework.stereotype.Component

// The logo slice reports its changes to the domain service of the audit slice
@Component
class LogoAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: Logo?,
        new: Logo?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "LOGO", id = item.id.toString(), old = old, new = new)
    }
}
