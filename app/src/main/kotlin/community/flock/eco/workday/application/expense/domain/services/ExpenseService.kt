package community.flock.eco.workday.application.expense.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.model.Status
import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.expense.domain.model.DeleteExpenseEvent
import community.flock.eco.workday.application.expense.domain.model.Expense
import community.flock.eco.workday.application.expense.domain.ports.ExpensePersistencePort
import java.util.UUID

class ExpenseService(
    private val expenseRepository: ExpensePersistencePort,
    private val applicationEventPublisher: ApplicationEventPublisherPort,
) {
    fun findAll(pageable: Pageable): Page<Expense<*>> =
        expenseRepository
            .findAll(pageable)

    fun findById(id: UUID): Expense<*>? =
        expenseRepository
            .findByIdOrNull(id)

    fun findAllByPersonUuid(
        personId: UUID,
        pageable: Pageable,
    ): Page<Expense<*>> =
        expenseRepository
            .findAllByPersonUuid(personId, pageable)

    fun findAllByPersonUserCode(
        personCode: String,
        pageable: Pageable,
    ): Page<Expense<*>> =
        expenseRepository
            .findAllByPersonUserCode(personCode, pageable)

    fun deleteById(id: UUID): Expense<*>? =
        expenseRepository
            .delete(id)
            ?.also {
                // TODO: nobody listens to this event, can we remove?
                //  especially since 'this' is removed from the hibernate cache
                applicationEventPublisher.publishEvent(DeleteExpenseEvent(it))
            }

    fun findAllByStatus(status: Status): List<Expense<*>> = expenseRepository.findAllByStatus(status)
}
