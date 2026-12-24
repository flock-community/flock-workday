package community.flock.eco.workday.application.expense.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.expense.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.expense.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.expense.domain.model.CostExpense
import community.flock.eco.workday.application.expense.domain.ports.CostExpensePersistencePort
import community.flock.eco.workday.application.expense.domain.ports.PersonPort
import jakarta.persistence.EntityManager
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

// The expense refers to its person by id only: the person comes from the person slice, through the person port.
@Component
@Transactional
class CostExpensePersistenceAdapter(
    private val costExpenseRepository: CostExpenseRepository,
    private val personPort: PersonPort,
    private val entityManager: EntityManager,
) : CostExpensePersistencePort {
    override fun create(costExpense: CostExpense<*>): CostExpense<*> =
        costExpenseRepository
            .save(costExpense.toEntity())
            .toDomain(costExpense.person)

    override fun findById(id: UUID): CostExpense<*>? =
        costExpenseRepository
            .findByIdOrNull(id)
            ?.let { it.toDomain(personPort.findAllByInternalIds(setOf(it.personId)).single()) }

    override fun findByIdForUpdate(id: UUID): CostExpense<*>? =
        costExpenseRepository
            .findByIdOrNull(id)
            ?.let(entityManager::locked)
            ?.let { it.toDomain(personPort.findAllByInternalIds(setOf(it.personId)).single()) }

    override fun updateIfExists(
        id: UUID,
        costExpense: CostExpense<*>,
    ): CostExpense<*>? {
        require(costExpense.id == id) { "Cannot update expense with different id" }
        return costExpenseRepository
            .existsById(id)
            .takeIf { it }
            ?.let { costExpenseRepository.save(costExpense.toEntity()) }
            ?.toDomain(costExpense.person)
    }
}
