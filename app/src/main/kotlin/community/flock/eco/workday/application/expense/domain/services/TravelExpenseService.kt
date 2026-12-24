package community.flock.eco.workday.application.expense.domain.services

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.expense.domain.model.CreateExpenseEvent
import community.flock.eco.workday.application.expense.domain.model.TravelExpense
import community.flock.eco.workday.application.expense.domain.model.UpdateExpenseEvent
import community.flock.eco.workday.application.expense.domain.ports.AuditPort
import community.flock.eco.workday.application.expense.domain.ports.TravelExpenseMailPort
import community.flock.eco.workday.application.expense.domain.ports.TravelExpensePersistencePort
import java.util.UUID

class TravelExpenseService(
    private val travelExpenseRepository: TravelExpensePersistencePort,
    private val applicationEventPublisher: ApplicationEventPublisherPort,
    private val travelExpenseMailService: TravelExpenseMailPort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    fun create(travelExpense: TravelExpense<*>): TravelExpense<*> =
        transaction
            .inTransaction { travelExpenseRepository.create(travelExpense).also { audit.record(old = null, new = it) } }
            .also {
                applicationEventPublisher.publishEvent(CreateExpenseEvent(it))
                travelExpenseMailService.sendNotification(it)
            }

    fun update(
        id: UUID,
        input: TravelExpense<*>,
        isUpdatedByOwner: Boolean,
    ): TravelExpense<*>? =
        transaction
            .inTransaction {
                travelExpenseRepository.findByIdForUpdate(id)?.let { existing ->
                    travelExpenseRepository.updateIfExists(id, input).also { audit.record(old = existing, new = it) }
                }
            }?.also {
                applicationEventPublisher.publishEvent(UpdateExpenseEvent(it))
                if (!isUpdatedByOwner) {
                    travelExpenseMailService.sendUpdate(it)
                }
            }
}
