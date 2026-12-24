package community.flock.eco.workday.application.person.adapters.outbound.audit

import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonPhoto
import community.flock.eco.workday.application.person.domain.ports.AuditPort
import org.springframework.stereotype.Component

// The person slice reports its changes to the domain service of the audit slice
@Component
class PersonAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: Person?,
        new: Person?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "PERSON", id = item.internalId.toString(), old = old, new = new)
    }

    override fun recordPhoto(
        old: PersonPhoto?,
        new: PersonPhoto?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = "PERSON_PHOTO", id = item.personId.toString(), old = old, new = new)
    }
}
