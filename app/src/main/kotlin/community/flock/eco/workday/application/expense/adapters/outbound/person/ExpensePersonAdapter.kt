package community.flock.eco.workday.application.expense.adapters.outbound.person

import community.flock.eco.workday.application.expense.domain.model.ExpensePerson
import community.flock.eco.workday.application.expense.domain.ports.PersonPort
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.stereotype.Component
import java.util.UUID

// The expense slice takes the persons from the domain service of the person slice
@Component
class ExpensePersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findByUuid(uuid: UUID): ExpensePerson? = personService.findByUuid(uuid)?.toExpensePerson()
}
