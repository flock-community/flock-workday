package community.flock.eco.workday.application.cv.domain.ports

import community.flock.eco.workday.application.cv.domain.model.Cv

/**
 * The audit trail of the audit slice, as the cv slice uses it. It gets the state from before a
 * change and the one after, in the same unit of work: no old state for something new, and no
 * new state for something deleted.
 */
fun interface AuditPort {
    fun record(
        old: Cv?,
        new: Cv?,
    )
}
