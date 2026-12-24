package community.flock.eco.workday.application.laptop.adapters.outbound.audit

import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.laptop.domain.model.Laptop
import community.flock.eco.workday.application.laptop.domain.ports.AuditPort
import org.springframework.stereotype.Component

// The laptop slice reports its changes to the domain service of the audit slice
@Component
class LaptopAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: Laptop?,
        new: Laptop?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "LAPTOP", id = item.internalId.toString(), old = old, new = new)
    }
}
