package community.flock.eco.workday.application.expense.mapper

import community.flock.eco.workday.api.model.CostExpenseInput
import community.flock.eco.workday.api.model.TravelExpenseInput
import community.flock.eco.workday.application.common.domain.ApprovalStatus
import community.flock.eco.workday.application.common.domain.Document
import community.flock.eco.workday.application.common.domain.Status
import community.flock.eco.workday.application.common.mapper.toDomain
import community.flock.eco.workday.application.common.mapper.toEntity
import community.flock.eco.workday.application.document.mapper.toDomain
import community.flock.eco.workday.application.document.mapper.toEntity
import community.flock.eco.workday.application.expense.domain.CostExpense
import community.flock.eco.workday.application.expense.domain.TravelExpense
import community.flock.eco.workday.application.person.mapper.toDomain
import community.flock.eco.workday.application.person.mapper.toEntity
import community.flock.eco.workday.application.person.model.Person
import community.flock.eco.workday.application.person.service.PersonEntityFinder
import community.flock.kmapper.mapper
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.api.model.ExpenseStatus as StatusApi
import community.flock.eco.workday.application.expense.model.CostExpense as CostExpenseEntity
import community.flock.eco.workday.application.expense.model.TravelExpense as TravelExpenseEntity

@Component
class TravelExpenseMapper(
    private val personService: PersonEntityFinder,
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
            personService
                .findByUuid(UUID.fromString(input.personId.value))
                ?.toDomain()
                ?: error("Cannot find person"),
    )
}

@Component
class CostExpenseMapper(
    private val personService: PersonEntityFinder,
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
            personService
                .findByUuid(UUID.fromString(input.personId.value))
                ?.toDomain()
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

fun TravelExpense<*>.toEntity(personEntity: Person): TravelExpenseEntity =
    mapper {
        person = personEntity
        status = it.status.toEntity()
    }

// Written out by hand: K-Mapper cannot map into a generic class such as TravelExpense<T>.
fun TravelExpenseEntity.toDomain(): TravelExpense<ApprovalStatus> =
    TravelExpense(
        id = id,
        date = date,
        description = description,
        person = person.toDomain(),
        status = status.toDomain(),
        distance = distance,
        allowance = allowance,
    )

fun CostExpense<*>.toEntity(personReference: Person): CostExpenseEntity =
    mapper {
        person = personReference
        status = it.status.toEntity()
        files = it.files.map { file -> file.toEntity() }.toMutableList()
    }

// Written out by hand: K-Mapper cannot map into a generic class such as CostExpense<T>.
fun CostExpenseEntity.toDomain(): CostExpense<ApprovalStatus> =
    CostExpense(
        id = id,
        date = date,
        description = description,
        person = person.toDomain(),
        status = status.toDomain(),
        amount = amount,
        files = files.map { it.toDomain() },
    )
