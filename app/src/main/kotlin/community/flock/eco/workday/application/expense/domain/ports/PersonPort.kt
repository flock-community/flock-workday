package community.flock.eco.workday.application.expense.domain.ports

import community.flock.eco.workday.application.expense.domain.model.ExpensePerson
import java.util.UUID

/** The persons of the person slice, as the expense slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): ExpensePerson?
}
