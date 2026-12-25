package community.flock.eco.workday.application.audit.domain.ports

import community.flock.eco.workday.application.audit.domain.model.AuditContent
import community.flock.eco.workday.application.audit.domain.model.AuditDescription

/** Turns the domain objects of any slice into what the audit trail stores of them. */
interface AuditContentPort {
    /** The content for an item that went from [old] to [new]: created without an old state, deleted without a new one. */
    fun of(
        old: Any?,
        new: Any?,
    ): AuditContent

    /** What stored [content] tells to somebody who reads it. */
    fun describe(content: AuditContent): AuditDescription
}
