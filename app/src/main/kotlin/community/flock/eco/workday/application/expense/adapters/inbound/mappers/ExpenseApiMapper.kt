package community.flock.eco.workday.application.expense.adapters.inbound.mappers

import community.flock.eco.workday.api.model.CostExpenseInput
import community.flock.eco.workday.api.model.TravelExpenseInput
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Document
import community.flock.eco.workday.application.common.domain.model.Status
import community.flock.eco.workday.application.expense.domain.model.CostExpense
import community.flock.eco.workday.application.expense.domain.model.TravelExpense
import community.flock.eco.workday.application.expense.domain.services.ExpenseService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.api.model.ExpenseStatus as StatusApi

@Component
class TravelExpenseMapper(
    private val expenseService: ExpenseService,
) {
    fun consume(
        input: TravelExpenseInput,
        id: UUID? = null,
    ) = TravelExpense(
        id = id ?: UUID.randomUUID(),
        date = LocalDate.parse(input.date),
        description = input.description,
        distance = input.distance.toString().toDouble(),
        allowance = input.allowance.toString().toDouble(),
        status = input.status.consumeStatus(),
        person =
            expenseService
                .findPerson(UUID.fromString(input.personId.value))
                ?: error("Cannot find person"),
    )
}

@Component
class CostExpenseMapper(
    private val expenseService: ExpenseService,
) {
    fun consume(
        input: CostExpenseInput,
        id: UUID? = null,
    ) = CostExpense(
        id = id ?: UUID.randomUUID(),
        date = LocalDate.parse(input.date),
        description = input.description,
        amount = input.amount.toString().toDouble(),
        files =
            input.files
                .map {
                    Document(
                        name = it.name,
                        file = UUID.fromString(it.file.value),
                    )
                },
        status = input.status.consumeStatus(),
        person =
            expenseService
                .findPerson(UUID.fromString(input.personId.value))
                ?: error("Cannot find person"),
    )
}

fun StatusApi.consumeStatus(): ApprovalStatus =
    when (this) {
        StatusApi.REQUESTED -> ApprovalStatus.REQUESTED
        StatusApi.APPROVED -> ApprovalStatus.APPROVED
        StatusApi.REJECTED -> ApprovalStatus.REJECTED
        StatusApi.DONE -> ApprovalStatus.DONE
    }

fun StatusApi.consume(): Status =
    when (this) {
        StatusApi.REQUESTED -> Status.REQUESTED
        StatusApi.APPROVED -> Status.APPROVED
        StatusApi.REJECTED -> Status.REJECTED
        StatusApi.DONE -> Status.DONE
    }
