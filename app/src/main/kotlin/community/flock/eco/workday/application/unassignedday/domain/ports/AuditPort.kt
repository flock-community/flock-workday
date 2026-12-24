package community.flock.eco.workday.application.unassignedday.domain.ports

import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDay

/**
 * The audit trail of the audit slice, as the unassignedday slice uses it. It gets the state from before a
 * change and the one after, in the same unit of work: no old state for something new, and no
 * new state for something deleted.
 */
fun interface AuditPort {
    fun record(
        old: UnassignedDay?,
        new: UnassignedDay?,
    )
}
