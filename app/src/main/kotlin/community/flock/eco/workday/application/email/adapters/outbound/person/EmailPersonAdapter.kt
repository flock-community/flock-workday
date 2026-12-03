package community.flock.eco.workday.application.email.adapters.outbound.person

import community.flock.eco.workday.application.email.domain.model.ReminderRecipient
import community.flock.eco.workday.application.email.domain.ports.PersonPort
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.stereotype.Component
import java.util.UUID

// The email slice takes the persons from the domain service of the person slice
@Component
class EmailPersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findRecipient(uuid: UUID): ReminderRecipient? =
        personService.findByUuid(uuid)?.let {
            ReminderRecipient(
                firstname = it.firstname,
                email = it.email,
                reminders = it.reminders,
                receiveEmail = it.receiveEmail,
            )
        }
}
