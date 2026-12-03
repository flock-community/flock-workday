package community.flock.eco.workday.application.expense.adapters.outbound.database.mappers

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Document
import community.flock.eco.workday.application.expense.adapters.outbound.database.model.CostExpenseFile
import community.flock.eco.workday.application.expense.domain.model.CostExpense
import community.flock.eco.workday.application.expense.domain.model.ExpensePerson
import community.flock.eco.workday.application.expense.domain.model.TravelExpense
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.expense.adapters.outbound.database.model.CostExpense as CostExpenseEntity
import community.flock.eco.workday.application.expense.adapters.outbound.database.model.TravelExpense as TravelExpenseEntity

fun TravelExpense<*>.toEntity(): TravelExpenseEntity =
    mapper {
        personId = it.person.internalId
        status = it.status.toEntity()
    }

// Written out by hand: K-Mapper cannot map into a generic class such as TravelExpense<T>.

/** The domain travel expense of [this] entity; [person] is the person its person id refers to. */
fun TravelExpenseEntity.toDomain(person: ExpensePerson): TravelExpense<ApprovalStatus> =
    TravelExpense(
        id = id,
        date = date,
        description = description,
        person = person,
        status = status.toDomain(),
        distance = distance,
        allowance = allowance,
    )

fun CostExpense<*>.toEntity(): CostExpenseEntity =
    mapper {
        personId = it.person.internalId
        status = it.status.toEntity()
        files = it.files.map { file -> file.toEntity() }.toMutableList()
    }

// Written out by hand: K-Mapper cannot map into a generic class such as CostExpense<T>.

/** The domain cost expense of [this] entity; [person] is the person its person id refers to. */
fun CostExpenseEntity.toDomain(person: ExpensePerson): CostExpense<ApprovalStatus> =
    CostExpense(
        id = id,
        date = date,
        description = description,
        person = person,
        status = status.toDomain(),
        amount = amount,
        files = files.map { it.toDomain() },
    )

fun Document.toEntity(): CostExpenseFile = mapper()

fun CostExpenseFile.toDomain(): Document = mapper()
