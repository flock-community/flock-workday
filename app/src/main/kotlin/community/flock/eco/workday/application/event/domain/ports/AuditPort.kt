package community.flock.eco.workday.application.event.domain.ports

import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventRating

/**
 * The audit trail of the audit slice, as the event slice uses it. It gets the state from before a
 * change and the one after, in the same unit of work: no old state for something new, and no
 * new state for something deleted.
 */
interface AuditPort {
    fun record(
        old: Event?,
        new: Event?,
    )

    fun recordRating(
        old: EventRating?,
        new: EventRating?,
    )
}
