package community.flock.eco.workday.application.project.domain.ports

import community.flock.eco.workday.application.project.domain.model.Project

/**
 * The audit trail of the audit slice, as the project slice uses it. It gets the state from before a
 * change and the one after, in the same unit of work: no old state for something new, and no
 * new state for something deleted.
 */
fun interface AuditPort {
    fun record(
        old: Project?,
        new: Project?,
    )
}
