package community.flock.eco.workday.application.budget.domain.services

import community.flock.eco.workday.application.budget.domain.model.AbsenceReason
import community.flock.eco.workday.application.budget.domain.model.BudgetCategory
import community.flock.eco.workday.application.budget.domain.model.MissedHackDay
import community.flock.eco.workday.application.budget.domain.model.PersonBudgetEvent
import community.flock.eco.workday.application.budget.domain.model.PersonBudgetItem
import community.flock.eco.workday.application.budget.domain.model.PersonBudgetSummary
import community.flock.eco.workday.application.budget.domain.ports.ContractPort
import community.flock.eco.workday.application.budget.domain.ports.EventPort
import community.flock.eco.workday.application.common.domain.model.ContractPeriod
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

class BudgetSummaryService(
    private val contractPort: ContractPort,
    private val eventPort: EventPort,
) {
    fun getSummary(
        personId: UUID,
        year: Int,
    ): PersonBudgetSummary {
        val from = LocalDate.of(year, 1, 1)
        val to = LocalDate.of(year, 12, 31)
        val period = ContractPeriod(from, to)
        val internalContracts = contractPort.findAllActiveInternalByPerson(from, to, personId)
        val eventDays =
            eventPort
                .findAllAttendancesOfPerson(from, to, personId)
                .filter { it.from <= to && it.to >= from }

        val hackHoursBudget = internalContracts.map { it.hackHoursIn(period) }.sum()
        val trainingHoursBudget = internalContracts.map { it.trainingHoursIn(period) }.sum()
        val trainingMoneyBudget = internalContracts.map { it.trainingMoneyIn(period) }.sum()

        val hackDays = eventDays.filter { it.category == BudgetCategory.HACK }
        val trainingDays = eventDays.filter { it.category == BudgetCategory.TRAINING }
        val hackDayAbsences = eventPort.findAllMissedHackDays(year, personId)
        val hackHoursUsed =
            hackDays.sumOf { it.hours }.toBigDecimal() + hackDayAbsences.holidayHours() + hackDayAbsences.sickHours()
        val trainingHoursUsed = trainingDays.sumOf { it.hours }.toBigDecimal()
        val trainingMoneyUsed = trainingDays.sumOf { it.cost ?: BigDecimal.ZERO }

        val budgetBearingDays = hackDays + trainingDays
        val attendedEvents =
            budgetBearingDays.map {
                PersonBudgetEvent(
                    eventCode = it.eventCode,
                    description = it.eventDescription,
                    from = it.eventFrom,
                    hours = it.hours,
                    cost = it.cost,
                    category = it.category!!,
                )
            }
        val missedHackDays =
            hackDayAbsences.flatMap { absence ->
                listOf(
                    AbsenceReason.HOLIDAY to absence.holidayHours,
                    AbsenceReason.SICK to absence.sickHours,
                ).filter { (_, hours) -> hours > BigDecimal.ZERO }
                    .map { (reason, hours) ->
                        PersonBudgetEvent(
                            eventCode = absence.eventCode,
                            description = absence.eventDescription,
                            from = absence.date,
                            hours = hours.toDouble(),
                            cost = null,
                            category = BudgetCategory.HACK,
                            absence = reason,
                        )
                    }
            }
        val events = (attendedEvents + missedHackDays).sortedBy { it.from }

        return PersonBudgetSummary(
            hackTimeBudget = PersonBudgetItem(hackHoursBudget, hackHoursUsed),
            trainingTimeBudget = PersonBudgetItem(trainingHoursBudget, trainingHoursUsed),
            trainingMoneyBudget = PersonBudgetItem(trainingMoneyBudget, trainingMoneyUsed),
            events = events,
        )
    }

    private fun List<MissedHackDay>.holidayHours(): BigDecimal = map { it.holidayHours }.sum()

    private fun List<MissedHackDay>.sickHours(): BigDecimal = map { it.sickHours }.sum()

    private fun Iterable<BigDecimal>.sum(): BigDecimal = fold(BigDecimal.ZERO) { acc, cur -> acc + cur }
}
