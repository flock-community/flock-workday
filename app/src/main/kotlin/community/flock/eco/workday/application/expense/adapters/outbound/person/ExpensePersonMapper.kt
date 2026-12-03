package community.flock.eco.workday.application.expense.adapters.outbound.person

import community.flock.eco.workday.application.expense.domain.model.ExpensePerson
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.kmapper.mapper

/** A person of the person slice as the expense slice knows it. */
fun Person.toExpensePerson(): ExpensePerson =
    mapper {
        userCode = it.user?.code
    }
