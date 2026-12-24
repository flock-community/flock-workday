package community.flock.eco.workday.application.expense.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.model.Status
import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.expense.domain.model.DeleteExpenseEvent
import community.flock.eco.workday.application.expense.domain.model.Expense
import community.flock.eco.workday.application.expense.domain.model.ExpensePerson
import community.flock.eco.workday.application.expense.domain.ports.AuditPort
import community.flock.eco.workday.application.expense.domain.ports.ExpensePersistencePort
import community.flock.eco.workday.application.expense.domain.ports.PersonPort
import java.util.UUID

class ExpenseService(
    private val expenseRepository: ExpensePersistencePort,
    private val applicationEventPublisher: ApplicationEventPublisherPort,
    private val personPort: PersonPort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    /** The person with [uuid] as an expense knows it, if there is one. */
    fun findPerson(uuid: UUID): ExpensePerson? = personPort.findByUuid(uuid)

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
        transaction
            .inTransaction { expenseRepository.delete(id)?.also { audit.record(old = it, new = null) } }
            ?.also {
                // TODO: nobody listens to this event, can we remove?
                //  especially since 'this' is removed from the hibernate cache
                applicationEventPublisher.publishEvent(DeleteExpenseEvent(it))
            }

    fun findAllByStatus(status: Status): List<Expense<*>> = expenseRepository.findAllByStatus(status)
}
