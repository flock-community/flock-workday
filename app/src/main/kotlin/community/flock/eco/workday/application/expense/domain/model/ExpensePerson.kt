package community.flock.eco.workday.application.expense.domain.model

import java.util.UUID

/** A person as the expense slice knows it: who claims an expense. [userCode] is the code of the person's user, if they have one. */
data class ExpensePerson(
    val internalId: Long,
    val uuid: UUID,
    val firstname: String,
    val lastname: String,
    val email: String,
    val active: Boolean,
    val receiveEmail: Boolean,
    val userCode: String?,
) {
    fun getFullName(): String = "$firstname $lastname"
}
