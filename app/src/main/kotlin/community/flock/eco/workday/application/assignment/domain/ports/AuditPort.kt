package community.flock.eco.workday.application.assignment.domain.ports

import community.flock.eco.workday.application.assignment.domain.model.Assignment

/**
 * The audit trail of the audit slice, as the assignment slice uses it. It gets the state from before a
 * change and the one after, in the same unit of work: no old state for something new, and no
 * new state for something deleted.
 */
fun interface AuditPort {
    fun record(
        old: Assignment?,
        new: Assignment?,
    )
}
