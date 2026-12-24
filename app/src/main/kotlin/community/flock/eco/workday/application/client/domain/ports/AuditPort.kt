package community.flock.eco.workday.application.client.domain.ports

import community.flock.eco.workday.application.client.domain.model.Client

/**
 * The audit trail of the audit slice, as the client slice uses it. It gets the state from before a
 * change and the one after, in the same unit of work: no old state for something new, and no
 * new state for something deleted.
 */
fun interface AuditPort {
    fun record(
        old: Client?,
        new: Client?,
    )
}
