package community.flock.eco.workday.application.expense.domain.ports

import community.flock.eco.workday.application.expense.domain.model.ExpensePerson
import java.util.UUID

/** The persons of the person slice, as the expense slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): ExpensePerson?

    /** The person whose user has [userCode], if there is one. */
    fun findByUserCode(userCode: String): ExpensePerson?

    /** The persons with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<ExpensePerson>
}
