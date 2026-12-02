package community.flock.eco.workday.application.budget.adapters.inbound.mappers

import community.flock.eco.workday.application.budget.domain.model.PersonBudgetEvent
import community.flock.eco.workday.application.budget.domain.model.PersonBudgetItem
import community.flock.eco.workday.application.budget.domain.model.PersonBudgetSummary
import community.flock.eco.workday.api.model.BudgetEvent as BudgetEventApi
import community.flock.eco.workday.api.model.BudgetItem as BudgetItemApi
import community.flock.eco.workday.api.model.BudgetSummaryResponse as BudgetSummaryResponseApi

fun PersonBudgetSummary.produce(): BudgetSummaryResponseApi =
    BudgetSummaryResponseApi(
        hackTimeBudget = hackTimeBudget.produce(),
        trainingTimeBudget = trainingTimeBudget.produce(),
        trainingMoneyBudget = trainingMoneyBudget.produce(),
        events = events.map { it.produce() },
    )

private fun PersonBudgetEvent.produce(): BudgetEventApi =
    BudgetEventApi(
        eventCode = eventCode,
        description = description,
        from = from.toString(),
        hours = hours,
        cost = cost?.toDouble(),
        category = category.name,
        absence = absence?.name,
    )

private fun PersonBudgetItem.produce(): BudgetItemApi =
    BudgetItemApi(
        budget = budget.toDouble(),
        used = used.toDouble(),
        available = available.toDouble(),
    )
