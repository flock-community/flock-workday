package community.flock.eco.workday.application.sickday.adapters.outbound.audit

import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.sickday.domain.ports.AuditPort
import org.springframework.stereotype.Component

// The sickday slice reports its changes to the domain service of the audit slice
@Component
class SickDayAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: SickDay?,
        new: SickDay?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "SICK_DAY", id = item.internalId.toString(), old = old, new = new)
    }
}
