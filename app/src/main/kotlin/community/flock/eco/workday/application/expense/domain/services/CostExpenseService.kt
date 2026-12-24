package community.flock.eco.workday.application.expense.domain.services

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.expense.domain.model.CostExpense
import community.flock.eco.workday.application.expense.domain.model.CreateExpenseEvent
import community.flock.eco.workday.application.expense.domain.model.UpdateExpenseEvent
import community.flock.eco.workday.application.expense.domain.ports.AuditPort
import community.flock.eco.workday.application.expense.domain.ports.CostExpenseMailPort
import community.flock.eco.workday.application.expense.domain.ports.CostExpensePersistencePort
import java.util.UUID

class CostExpenseService(
    private val costExpenseRepository: CostExpensePersistencePort,
    private val applicationEventPublisher: ApplicationEventPublisherPort,
    private val costExpenseMailService: CostExpenseMailPort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    fun create(costExpense: CostExpense<*>): CostExpense<*> =
        transaction
            .inTransaction { costExpenseRepository.create(costExpense).also { audit.record(old = null, new = it) } }
            .also {
                applicationEventPublisher.publishEvent(CreateExpenseEvent(it))
                costExpenseMailService.sendNotification(it)
            }

    fun update(
        id: UUID,
        input: CostExpense<*>,
        isUpdatedByOwner: Boolean,
    ): CostExpense<*>? =
        transaction
            .inTransaction {
                costExpenseRepository.findByIdForUpdate(id)?.let { existing ->
                    costExpenseRepository.updateIfExists(id, input).also { audit.record(old = existing, new = it) }
                }
            }?.also {
                applicationEventPublisher.publishEvent(UpdateExpenseEvent(it))
                if (!isUpdatedByOwner) {
                    costExpenseMailService.sendUpdate(it)
                }
            }
}
