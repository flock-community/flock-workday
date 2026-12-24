package community.flock.eco.workday.application.audit.domain.ports

import community.flock.eco.workday.application.audit.domain.model.AuditContent

/** Turns the domain objects of any slice into what the audit trail stores of them. */
interface AuditContentPort {
    /** The content for an item that was created or deleted. */
    fun of(item: Any): AuditContent

    /** The content for an item that was changed from [old] into [new]. */
    fun of(
        old: Any,
        new: Any,
    ): AuditContent
}
