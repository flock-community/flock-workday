package community.flock.eco.workday.application.expense.adapters.outbound.database

import community.flock.eco.workday.application.expense.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.expense.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.expense.domain.model.CostExpense
import community.flock.eco.workday.application.expense.domain.ports.CostExpensePersistencePort
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import jakarta.persistence.EntityManager
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Component
@Transactional
class CostExpensePersistenceAdapter(
    private val costExpenseRepository: CostExpenseRepository,
    private val entityManager: EntityManager,
) : CostExpensePersistencePort {
    override fun create(costExpense: CostExpense<*>): CostExpense<*> {
        val personReference = entityManager.getReference(Person::class.java, costExpense.person.internalId)
        return costExpenseRepository
            .save(costExpense.toEntity(personReference))
            .toDomain()
    }

    override fun findById(id: UUID): CostExpense<*>? =
        costExpenseRepository
            .findByIdOrNull(id)
            ?.toDomain()

    override fun updateIfExists(
        id: UUID,
        costExpense: CostExpense<*>,
    ): CostExpense<*>? {
        require(costExpense.id == id) { "Cannot update expense with different id" }
        return costExpenseRepository
            .existsById(id)
            .takeIf { it }
            ?.let {
                val personReference = entityManager.getReference(Person::class.java, costExpense.person.internalId)
                val entity = costExpense.toEntity(personReference)
                costExpenseRepository.save(entity)
            }?.toDomain()
    }
}
