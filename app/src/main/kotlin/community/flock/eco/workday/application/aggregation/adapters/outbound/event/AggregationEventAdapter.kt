package community.flock.eco.workday.application.aggregation.adapters.outbound.event

import community.flock.eco.workday.application.aggregation.domain.model.BudgetCategory
import community.flock.eco.workday.application.aggregation.domain.model.EventAttendance
import community.flock.eco.workday.application.aggregation.domain.model.EventDay
import community.flock.eco.workday.application.aggregation.domain.model.HackDayAbsence
import community.flock.eco.workday.application.aggregation.domain.model.Person
import community.flock.eco.workday.application.aggregation.domain.ports.EventPort
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.event.domain.model.BudgetCategory as EventBudgetCategory
import community.flock.eco.workday.application.event.domain.model.EventAttendance as EventAttendanceModel
import community.flock.eco.workday.application.event.domain.model.HackDayAbsence as HackDayAbsenceModel

// The aggregation slice takes the event attendances and missed hack days from the domain services of the event slice
@Component
class AggregationEventAdapter(
    private val eventService: EventService,
    private val hackDayAbsenceService: HackDayAbsenceService,
) : EventPort {
    override fun findAllActiveAttendances(
        from: LocalDate,
        to: LocalDate,
    ): List<EventAttendance> = eventService.findAllActiveAttendances(from, to).map { it.toSource() }

    override fun findAllActiveAttendancesByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<EventAttendance> = eventService.findAllActiveAttendancesByPerson(from, to, personUuid).map { it.toSource() }

    override fun findAllByYear(year: Int): List<HackDayAbsence> = hackDayAbsenceService.findAllByYear(year).map { it.toSource() }

    override fun findAllByYearAndPerson(
        year: Int,
        personId: UUID,
    ): List<HackDayAbsence> = hackDayAbsenceService.findAllByYearAndPerson(year, personId).map { it.toSource() }

    private fun EventAttendanceModel.toSource(): EventAttendance =
        EventAttendance(
            eventDay =
                EventDay(
                    from = eventDay.from,
                    to = eventDay.to,
                    hours = eventDay.hours,
                    days = eventDay.days,
                    person = eventDay.person.let { Person(it.internalId, it.uuid, it.firstname, it.lastname, it.active) },
                ),
            budgetCategory = budgetCategory?.toSource(),
        )

    private fun EventBudgetCategory.toSource(): BudgetCategory =
        when (this) {
            EventBudgetCategory.HACK -> BudgetCategory.HACK
            EventBudgetCategory.TRAINING -> BudgetCategory.TRAINING
        }

    private fun HackDayAbsenceModel.toSource(): HackDayAbsence = HackDayAbsence(date, personId, holidayHours, sickHours)
}
