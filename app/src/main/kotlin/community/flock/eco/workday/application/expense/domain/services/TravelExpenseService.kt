package community.flock.eco.workday.application.expense.domain.services

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.expense.domain.model.CreateExpenseEvent
import community.flock.eco.workday.application.expense.domain.model.TravelExpense
import community.flock.eco.workday.application.expense.domain.model.UpdateExpenseEvent
import community.flock.eco.workday.application.expense.domain.ports.TravelExpenseMailPort
import community.flock.eco.workday.application.expense.domain.ports.TravelExpensePersistencePort
import java.util.UUID

class TravelExpenseService(
    private val travelExpenseRepository: TravelExpensePersistencePort,
    private val applicationEventPublisher: ApplicationEventPublisherPort,
    private val travelExpenseMailService: TravelExpenseMailPort,
) {
    fun create(travelExpense: TravelExpense<*>): TravelExpense<*> =
        travelExpenseRepository
            .create(travelExpense)
            .also {
                applicationEventPublisher.publishEvent(CreateExpenseEvent(it))
                travelExpenseMailService.sendNotification(it)
            }

    fun update(
        id: UUID,
        input: TravelExpense<*>,
        isUpdatedByOwner: Boolean,
    ): TravelExpense<*>? =
        travelExpenseRepository
            .updateIfExists(id, input)
            ?.also {
                applicationEventPublisher.publishEvent(UpdateExpenseEvent(it))
                if (!isUpdatedByOwner) {
                    travelExpenseMailService.sendUpdate(it)
                }
            }
}
