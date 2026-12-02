package community.flock.eco.workday.application.expense.domain.ports

import community.flock.eco.workday.application.common.domain.Page
import community.flock.eco.workday.application.common.domain.Pageable
import community.flock.eco.workday.application.common.domain.Status
import community.flock.eco.workday.application.expense.domain.model.Expense
import java.util.UUID

interface ExpensePersistencePort {
    fun findAll(pageable: Pageable): Page<Expense<*>>

    fun findByIdOrNull(id: UUID): Expense<*>?

    fun findAllByPersonUuid(
        personId: UUID,
        pageable: Pageable,
    ): Page<Expense<*>>

    fun findAllByPersonUserCode(
        personCode: String,
        pageable: Pageable,
    ): Page<Expense<*>>

    fun findAllByStatus(status: Status): List<Expense<*>>

    fun delete(id: UUID): Expense<*>?
}
