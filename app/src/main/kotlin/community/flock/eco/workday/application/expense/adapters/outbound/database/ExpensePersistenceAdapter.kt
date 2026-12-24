package community.flock.eco.workday.application.expense.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPageOf
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.model.Status
import community.flock.eco.workday.application.expense.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.expense.domain.model.Expense
import community.flock.eco.workday.application.expense.domain.model.ExpensePerson
import community.flock.eco.workday.application.expense.domain.ports.ExpensePersistencePort
import community.flock.eco.workday.application.expense.domain.ports.PersonPort
import jakarta.persistence.EntityManager
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import community.flock.eco.workday.application.expense.adapters.outbound.database.model.CostExpense as CostExpenseEntity
import community.flock.eco.workday.application.expense.adapters.outbound.database.model.Expense as ExpenseEntity
import community.flock.eco.workday.application.expense.adapters.outbound.database.model.TravelExpense as TravelExpenseEntity

// An expense refers to its person by id only: the persons come from the person slice, through the
// person port of the expense slice, loaded in one go for a list of expenses.
@Component
class ExpensePersistenceAdapter(
    private val expenseRepository: ExpenseRepository,
    private val personPort: PersonPort,
    private val entityManager: EntityManager,
) : ExpensePersistencePort {
    override fun findAll(pageable: Pageable): Page<Expense<*>> =
        expenseRepository
            .findAll(pageable.toEntity())
            .toDomainPageOf { it.toExpenseDomain(personPort) }

    override fun findByIdOrNull(id: UUID): Expense<*>? =
        expenseRepository
            .findByIdOrNull(id)
            ?.let { listOf(it).toExpenseDomain(personPort).single() }

    override fun findAllByPersonUuid(
        personId: UUID,
        pageable: Pageable,
    ): Page<Expense<*>> = findAllByPerson(personPort.findByUuid(personId), pageable)

    override fun findAllByPersonUserCode(
        personCode: String,
        pageable: Pageable,
    ): Page<Expense<*>> = findAllByPerson(personPort.findByUserCode(personCode), pageable)

    private fun findAllByPerson(
        person: ExpensePerson?,
        pageable: Pageable,
    ): Page<Expense<*>> =
        if (person == null) {
            Page(totalPages = 0, totalElements = 0, content = emptyList())
        } else {
            expenseRepository
                .findAllByPersonId(person.internalId, pageable.toEntity())
                .toDomainPageOf { it.toExpenseDomain(personPort, person) }
        }

    override fun findAllByStatus(status: Status): List<Expense<*>> =
        expenseRepository
            .findAllByStatus(status)
            .toList()
            .toExpenseDomain(personPort)

    @Transactional
    override fun delete(id: UUID): Expense<*>? =
        expenseRepository
            .findByIdOrNull(id)
            ?.let(entityManager::locked)
            ?.run {
                val expense = listOf(this).toExpenseDomain(personPort).single()
                expenseRepository.delete(this)
                expense
            }
}

/**
 * The domain expenses of [this] entities, with their persons loaded in one go from [personPort].
 * When all of them are of one [person] that is known already, the persons are not loaded.
 */
internal fun List<ExpenseEntity>.toExpenseDomain(
    personPort: PersonPort,
    person: ExpensePerson? = null,
): List<Expense<*>> {
    val persons =
        person?.let { mapOf(it.internalId to it) }
            ?: personPort.findAllByInternalIds(map { it.personId }.toSet()).associateBy { it.internalId }
    return map {
        val expensePerson = persons.getValue(it.personId)
        when (it) {
            is CostExpenseEntity -> it.toDomain(expensePerson)
            is TravelExpenseEntity -> it.toDomain(expensePerson)
            else -> error("Unsupported expense type")
        }
    }
}
