package community.flock.eco.workday.application.person.domain.ports

import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonPhoto

/**
 * The audit trail of the audit slice, as the person slice uses it. It gets the state from before a
 * change and the one after, in the same unit of work: no old state for something new, and no
 * new state for something deleted.
 */
interface AuditPort {
    fun record(
        old: Person?,
        new: Person?,
    )

    fun recordPhoto(
        old: PersonPhoto?,
        new: PersonPhoto?,
    )
}
