package community.flock.eco.workday.application.expense.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.expense.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.expense.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.expense.domain.model.TravelExpense
import community.flock.eco.workday.application.expense.domain.ports.PersonPort
import community.flock.eco.workday.application.expense.domain.ports.TravelExpensePersistencePort
import jakarta.persistence.EntityManager
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

// The expense refers to its person by id only: the person comes from the person slice, through the person port.
@Component
@Transactional
class TravelExpensePersistenceAdapter(
    private val travelExpenseRepository: TravelExpenseRepository,
    private val personPort: PersonPort,
    private val entityManager: EntityManager,
) : TravelExpensePersistencePort {
    override fun create(travelExpense: TravelExpense<*>): TravelExpense<*> =
        travelExpenseRepository
            .save(travelExpense.toEntity())
            .toDomain(travelExpense.person)

    override fun findById(id: UUID): TravelExpense<*>? =
        travelExpenseRepository
            .findByIdOrNull(id)
            ?.let { it.toDomain(personPort.findAllByInternalIds(setOf(it.personId)).single()) }

    override fun findByIdForUpdate(id: UUID): TravelExpense<*>? =
        travelExpenseRepository
            .findByIdOrNull(id)
            ?.let(entityManager::locked)
            ?.let { it.toDomain(personPort.findAllByInternalIds(setOf(it.personId)).single()) }

    override fun updateIfExists(
        id: UUID,
        travelExpense: TravelExpense<*>,
    ): TravelExpense<*>? {
        require(travelExpense.id == id) { "Cannot update expense with different id" }
        return travelExpenseRepository
            .existsById(id)
            .takeIf { it }
            ?.let { travelExpenseRepository.save(travelExpense.toEntity()) }
            ?.toDomain(travelExpense.person)
    }
}
