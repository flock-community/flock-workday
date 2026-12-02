package community.flock.eco.workday.application.budget.domain.services

import community.flock.eco.workday.application.budget.domain.model.PersonBudgetEvent
import community.flock.eco.workday.application.budget.domain.model.PersonBudgetItem
import community.flock.eco.workday.application.budget.domain.model.PersonBudgetSummary
import community.flock.eco.workday.application.contract.domain.model.ContractPeriod
import community.flock.eco.workday.application.contract.domain.model.InternalContract
import community.flock.eco.workday.application.contract.domain.model.hackHoursIn
import community.flock.eco.workday.application.contract.domain.model.trainingHoursIn
import community.flock.eco.workday.application.contract.domain.model.trainingMoneyIn
import community.flock.eco.workday.application.contract.domain.ports.ContractPersistencePort
import community.flock.eco.workday.application.event.domain.model.BudgetCategory
import community.flock.eco.workday.application.event.domain.model.HackDayAbsenceReason
import community.flock.eco.workday.application.event.domain.model.holidayHours
import community.flock.eco.workday.application.event.domain.model.sickHours
import community.flock.eco.workday.application.event.domain.ports.EventPersistencePort
import community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

class BudgetSummaryService(
    private val contractRepository: ContractPersistencePort,
    private val eventRepository: EventPersistencePort,
    private val hackDayAbsenceService: HackDayAbsenceService,
) {
    fun getSummary(
        personId: UUID,
        year: Int,
    ): PersonBudgetSummary {
        val from = LocalDate.of(year, 1, 1)
        val to = LocalDate.of(year, 12, 31)
        val period = ContractPeriod(from, to)
        val internalContracts =
            contractRepository.findAllActiveByPerson(from, to, personId).filterIsInstance<InternalContract>()
        // The attendances of the person, each with its event
        val eventDays =
            eventRepository
                .findAllAttendedByPerson(from, to, personId)
                .flatMap { event ->
                    event.eventDays
                        .filter { it.person.uuid == personId && it.from <= to && it.to >= from }
                        .map { event to it }
                }

        val hackHoursBudget = internalContracts.map { it.hackHoursIn(period) }.sum()
        val trainingHoursBudget = internalContracts.map { it.trainingHoursIn(period) }.sum()
        val trainingMoneyBudget = internalContracts.map { it.trainingMoneyIn(period) }.sum()

        val hackDays = eventDays.filter { (event, day) -> (day.budgetCategory ?: event.budgetCategory) == BudgetCategory.HACK }
        val trainingDays = eventDays.filter { (event, day) -> (day.budgetCategory ?: event.budgetCategory) == BudgetCategory.TRAINING }
        val hackDayAbsences = hackDayAbsenceService.findAllByYearAndPerson(year, personId)
        val hackHoursUsed =
            hackDays.sumOf { (_, day) -> day.hours }.toBigDecimal() + hackDayAbsences.holidayHours() + hackDayAbsences.sickHours()
        val trainingHoursUsed = trainingDays.sumOf { (_, day) -> day.hours }.toBigDecimal()
        val trainingMoneyUsed = trainingDays.sumOf { (_, day) -> day.cost ?: BigDecimal.ZERO }

        val budgetBearingDays = hackDays + trainingDays
        val attendedEvents =
            budgetBearingDays.map { (event, day) ->
                PersonBudgetEvent(
                    eventCode = event.code,
                    description = event.description,
                    from = event.from,
                    hours = day.hours,
                    cost = day.cost,
                    category = day.budgetCategory ?: event.budgetCategory!!,
                )
            }
        val missedHackDays =
            hackDayAbsences.flatMap { absence ->
                listOf(
                    HackDayAbsenceReason.HOLIDAY to absence.holidayHours,
                    HackDayAbsenceReason.SICK to absence.sickHours,
                ).filter { (_, hours) -> hours > BigDecimal.ZERO }
                    .map { (reason, hours) ->
                        PersonBudgetEvent(
                            eventCode = absence.event.code,
                            description = absence.event.description,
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

    private fun Iterable<BigDecimal>.sum(): BigDecimal = fold(BigDecimal.ZERO) { acc, cur -> acc + cur }
}
