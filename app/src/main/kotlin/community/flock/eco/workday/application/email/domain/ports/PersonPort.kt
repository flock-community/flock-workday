package community.flock.eco.workday.application.email.domain.ports

import community.flock.eco.workday.application.email.domain.model.ReminderRecipient
import java.util.UUID

/** The persons of the person slice, as the email slice uses them: as the recipients of a reminder. */
interface PersonPort {
    /** The person with [uuid] as a recipient, if there is one. */
    fun findRecipient(uuid: UUID): ReminderRecipient?
}
