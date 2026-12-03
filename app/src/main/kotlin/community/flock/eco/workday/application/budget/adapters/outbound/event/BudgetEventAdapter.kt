package community.flock.eco.workday.application.budget.adapters.outbound.event

import community.flock.eco.workday.application.budget.domain.model.BudgetAttendance
import community.flock.eco.workday.application.budget.domain.model.BudgetCategory
import community.flock.eco.workday.application.budget.domain.model.MissedHackDay
import community.flock.eco.workday.application.budget.domain.ports.EventPort
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.event.domain.model.BudgetCategory as EventBudgetCategory

// The budget slice takes the event attendances and missed hack days from the domain services of the event slice
@Component
class BudgetEventAdapter(
    private val eventService: EventService,
    private val hackDayAbsenceService: HackDayAbsenceService,
) : EventPort {
    // The budget category of an attendance overrides the one of its event
    override fun findAllAttendancesOfPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<BudgetAttendance> =
        eventService
            .findAllAttendedByPerson(from, to, personUuid)
            .flatMap { event ->
                event.eventDays
                    .filter { it.person.uuid == personUuid }
                    .map {
                        BudgetAttendance(
                            eventCode = event.code,
                            eventDescription = event.description,
                            eventFrom = event.from,
                            from = it.from,
                            to = it.to,
                            hours = it.hours,
                            cost = it.cost,
                            category = (it.budgetCategory ?: event.budgetCategory)?.toBudgetCategory(),
                        )
                    }
            }

    override fun findAllMissedHackDays(
        year: Int,
        personId: UUID,
    ): List<MissedHackDay> =
        hackDayAbsenceService
            .findAllByYearAndPerson(year, personId)
            .map { MissedHackDay(it.event.code, it.event.description, it.date, it.holidayHours, it.sickHours) }

    private fun EventBudgetCategory.toBudgetCategory(): BudgetCategory =
        when (this) {
            EventBudgetCategory.HACK -> BudgetCategory.HACK
            EventBudgetCategory.TRAINING -> BudgetCategory.TRAINING
        }
}
