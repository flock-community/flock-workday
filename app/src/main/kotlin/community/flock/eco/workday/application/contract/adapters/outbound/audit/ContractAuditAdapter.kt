package community.flock.eco.workday.application.contract.adapters.outbound.audit

import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.contract.domain.model.Contract
import community.flock.eco.workday.application.contract.domain.ports.AuditPort
import org.springframework.stereotype.Component

// The contract slice reports its changes to the domain service of the audit slice
@Component
class ContractAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: Contract?,
        new: Contract?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "CONTRACT_${item.type}", id = item.internalId.toString(), old = old, new = new)
    }
}
