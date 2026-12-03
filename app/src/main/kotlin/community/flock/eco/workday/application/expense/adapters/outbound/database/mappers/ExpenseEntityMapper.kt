package community.flock.eco.workday.application.expense.adapters.outbound.database.mappers

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.document.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.document.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.expense.adapters.outbound.person.toExpensePerson
import community.flock.eco.workday.application.expense.domain.model.CostExpense
import community.flock.eco.workday.application.expense.domain.model.TravelExpense
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.expense.adapters.outbound.database.model.CostExpense as CostExpenseEntity
import community.flock.eco.workday.application.expense.adapters.outbound.database.model.TravelExpense as TravelExpenseEntity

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
        person = person.toDomain().toExpensePerson(),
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
        person = person.toDomain().toExpensePerson(),
        status = status.toDomain(),
        amount = amount,
        files = files.map { it.toDomain() },
    )
