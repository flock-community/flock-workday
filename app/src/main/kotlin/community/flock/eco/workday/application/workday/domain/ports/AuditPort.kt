package community.flock.eco.workday.application.workday.domain.ports

import community.flock.eco.workday.application.workday.domain.model.WorkDay

/**
 * The audit trail of the audit slice, as the workday slice uses it. It gets the state from before a
 * change and the one after, in the same unit of work: no old state for something new, and no
 * new state for something deleted.
 */
fun interface AuditPort {
    fun record(
        old: WorkDay?,
        new: WorkDay?,
    )
}
