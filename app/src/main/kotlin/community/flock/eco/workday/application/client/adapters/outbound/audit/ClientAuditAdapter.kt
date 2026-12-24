package community.flock.eco.workday.application.client.adapters.outbound.audit

import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.client.domain.model.Client
import community.flock.eco.workday.application.client.domain.ports.AuditPort
import org.springframework.stereotype.Component

// The client slice reports its changes to the domain service of the audit slice
@Component
class ClientAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: Client?,
        new: Client?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "CLIENT", id = item.internalId.toString(), old = old, new = new)
    }
}
