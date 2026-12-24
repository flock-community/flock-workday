package community.flock.eco.workday.application.event.adapters.outbound.audit

import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventRating
import community.flock.eco.workday.application.event.domain.ports.AuditPort
import org.springframework.stereotype.Component

// The event slice reports its changes to the domain service of the audit slice
@Component
class EventAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: Event?,
        new: Event?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "EVENT", id = item.internalId.toString(), old = old, new = new)
    }

    override fun recordRating(
        old: EventRating?,
        new: EventRating?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "EVENT_RATING", id = "${item.eventCode}/${item.person.uuid}", old = old, new = new)
    }
}
