package community.flock.eco.workday.application.person.domain.services

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.isWorkingDay
import community.flock.eco.workday.application.common.domain.model.workingDayHoursPerDayInPeriod
import community.flock.eco.workday.application.contract.domain.model.Contract
import community.flock.eco.workday.application.contract.domain.model.ExternalContract
import community.flock.eco.workday.application.contract.domain.model.InternalContract
import community.flock.eco.workday.application.contract.domain.model.ManagementContract
import community.flock.eco.workday.application.contract.domain.model.ServiceContract
import community.flock.eco.workday.application.contract.domain.model.runsOn
import community.flock.eco.workday.application.contract.domain.ports.ContractPersistencePort
import community.flock.eco.workday.application.event.domain.ports.EventPersistencePort
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonReport
import community.flock.eco.workday.application.person.domain.model.PersonReportFigures
import community.flock.eco.workday.application.person.domain.model.PersonReportMonth
import community.flock.eco.workday.application.sickday.domain.ports.SickDayPersistencePort
import community.flock.eco.workday.application.workday.domain.ports.WorkDayPersistencePort
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth

class PersonReportService(
    private val contractRepository: ContractPersistencePort,
    private val workDayRepository: WorkDayPersistencePort,
    private val sickDayRepository: SickDayPersistencePort,
    private val leaveDayRepository: LeaveDayPersistencePort,
    private val eventRepository: EventPersistencePort,
) {
    /**
     * Report per person over the months [from] up to and including [to]. Without [from] the
     * report starts at the first month there is anything known about the person, without [to]
     * it ends at the current month. A person only gets the months they had a contract or
     * registered hours in. Rejected work, sick and leave days are left out.
     */
    fun personReport(
        from: YearMonth? = null,
        to: YearMonth? = null,
        person: Person? = null,
    ): List<PersonReport> {
        val start = from?.atDay(1) ?: LocalDate.EPOCH
        val end = (to ?: YearMonth.now()).atEndOfMonth()
        if (end < start) return emptyList()
        // Five queries, for everyone or for the one person, however many months there are
        val uuid = person?.uuid
        val allSickDays =
            uuid?.let { sickDayRepository.findAllActiveByPerson(start, end, it) } ?: sickDayRepository.findAllActive(start, end)
        val allLeaveDays =
            uuid?.let { leaveDayRepository.findAllActiveByPerson(start, end, it) } ?: leaveDayRepository.findAllActive(start, end)
        val allWorkDays =
            uuid?.let { workDayRepository.findAllActiveByPerson(start, end, it) } ?: workDayRepository.findAllActive(start, end)
        val allEventDays =
            uuid?.let { eventRepository.findAllActiveAttendancesByPerson(start, end, it) }
                ?: eventRepository.findAllActiveAttendances(start, end)
        val allContracts =
            uuid?.let { contractRepository.findAllActiveByPerson(start, end, it) } ?: contractRepository.findAllActive(start, end)
        val contractsPerPerson = allContracts.groupBy { it.person?.uuid }

        val contracts =
            allContracts.flatMap { contract ->
                val contractPerson = contract.person ?: return@flatMap emptyList()
                contract.monthsInPeriod(start, end).map { contractPerson to it }
            }
        val workDays =
            allWorkDays
                .filter { it.status != ApprovalStatus.REJECTED }
                .flatMap { workDay ->
                    val workPerson = workDay.assignment.person
                    val rate = workDay.assignment.hourlyRate.toBigDecimal()
                    val externalContracts = contractsPerPerson[workPerson.uuid].orEmpty().filterIsInstance<ExternalContract>()
                    hoursPerDay(workDay.from, workDay.to, workDay.hours, workDay.days, start, end)
                        .entries
                        .groupBy { YearMonth.from(it.key) }
                        .map { (yearMonth, days) ->
                            val hours = days.map { it.value }.sum()
                            workPerson.month(
                                yearMonth,
                                PersonReportFigures(
                                    workHours = hours,
                                    revenue = hours.multiply(rate),
                                    cost =
                                        days
                                            .map { (date, dayHours) ->
                                                externalContracts
                                                    .filter { it.runsOn(date) }
                                                    .map { it.hourlyRate.toBigDecimal().multiply(dayHours) }
                                                    .sum()
                                            }.sum(),
                                ),
                            )
                        }
                }
        val sickDays =
            allSickDays
                .filter { it.status != ApprovalStatus.REJECTED }
                .flatMap { sickDay ->
                    // Every sick day that was saved has a period and a person. One without cannot be
                    // reported on: that fails, as it did when the report read them straight from the database.
                    val sickFrom = checkNotNull(sickDay.from) { "Sick day ${sickDay.code} has no start" }
                    val sickTo = checkNotNull(sickDay.to) { "Sick day ${sickDay.code} has no end" }
                    hoursPerMonth(sickFrom, sickTo, sickDay.hours, sickDay.days, start, end).map { (yearMonth, hours) ->
                        val sickPerson = checkNotNull(sickDay.person) { "Sick day ${sickDay.code} has no person" }
                        sickPerson.month(yearMonth, PersonReportFigures(sickHours = hours))
                    }
                }
        val leaveDays =
            allLeaveDays
                .filter { it.status != ApprovalStatus.REJECTED }
                .flatMap { leaveDay ->
                    hoursPerMonth(leaveDay.from, leaveDay.to, leaveDay.hours, leaveDay.days, start, end).mapNotNull { (yearMonth, hours) ->
                        when (leaveDay.type) {
                            LeaveDayType.HOLIDAY -> PersonReportFigures(holidayHours = hours)
                            LeaveDayType.PAID_LEAVE -> PersonReportFigures(paidLeaveHours = hours)
                            LeaveDayType.PAID_PARENTAL_LEAVE -> PersonReportFigures(paidParentalLeaveHours = hours)
                            LeaveDayType.UNPAID_PARENTAL_LEAVE -> PersonReportFigures(unpaidParentalLeaveHours = hours)
                            // Plus days add to the leave balance, they are not time off
                            LeaveDayType.PLUSDAY -> null
                        }?.let { leaveDay.person.month(yearMonth, it) }
                    }
                }
        val eventDays =
            allEventDays.flatMap { attendance ->
                val eventDay = attendance.eventDay
                hoursPerMonth(eventDay.from, eventDay.to, eventDay.hours, eventDay.days, start, end).map { (yearMonth, hours) ->
                    eventDay.person.month(yearMonth, PersonReportFigures(eventHours = hours))
                }
            }

        // A person is told apart by uuid, and is in the report as first met
        val contributions = contracts + workDays + sickDays + leaveDays + eventDays
        return contributions
            .groupBy({ it.first.uuid }, { it })
            .values
            .map { ofPerson ->
                val months =
                    ofPerson
                        .map { it.second }
                        .groupBy { it.yearMonth }
                        .map { (_, sameMonth) -> sameMonth.reduce(PersonReportMonth::plus) }
                        .sortedBy { it.yearMonth }
                PersonReport(
                    person = ofPerson.first().first,
                    total = months.map { it.figures }.fold(PersonReportFigures(), PersonReportFigures::plus),
                    months = months,
                )
            }.sortedWith(compareBy({ it.person.lastname }, { it.person.firstname }))
    }

    private fun Person.month(
        yearMonth: YearMonth,
        figures: PersonReportFigures,
    ) = this to PersonReportMonth(yearMonth, emptySet(), figures)

    // The hours on each date between start and end, spread over the working days when the days were not filled in
    private fun hoursPerDay(
        from: LocalDate,
        to: LocalDate,
        hours: Double,
        days: List<Double>?,
        start: LocalDate,
        end: LocalDate,
    ): Map<LocalDate, BigDecimal> {
        val first = maxOf(from, start)
        val last = minOf(to, end)
        return if (last < first) emptyMap() else workingDayHoursPerDayInPeriod(from, to, hours, days, first, last)
    }

    private fun hoursPerMonth(
        from: LocalDate,
        to: LocalDate,
        hours: Double,
        days: List<Double>?,
        start: LocalDate,
        end: LocalDate,
    ): Map<YearMonth, BigDecimal> =
        hoursPerDay(from, to, hours, days, start, end)
            .entries
            .groupBy({ YearMonth.from(it.key) }, { it.value })
            .mapValues { (_, monthHours) -> monthHours.sum() }

    /**
     * Contract hours and fixed cost of this contract for every month it overlaps with the period.
     * The cost of an external contract depends on the hours worked, so it is not part of this.
     */
    private fun Contract.monthsInPeriod(
        start: LocalDate,
        end: LocalDate,
    ): List<PersonReportMonth> {
        val first = maxOf(from, start)
        val last = minOf(to ?: end, end)
        if (last < first) return emptyList()
        val hoursPerDay =
            when (this) {
                is InternalContract -> hoursPerWeek
                is ExternalContract -> hoursPerWeek
                is ManagementContract -> MANAGEMENT_HOURS_PER_WEEK
                is ServiceContract -> 0
            }.toBigDecimal().divide(BigDecimal.valueOf(5), 10, RoundingMode.HALF_UP)
        val monthlyCost =
            when (this) {
                is InternalContract -> monthlySalary
                is ManagementContract -> monthlyFee
                is ExternalContract, is ServiceContract -> 0.0
            }.toBigDecimal()
        return generateSequence(YearMonth.from(first)) { it.plusMonths(1) }
            .takeWhile { it <= YearMonth.from(last) }
            .map { yearMonth ->
                val firstDay = maxOf(first, yearMonth.atDay(1))
                val lastDay = minOf(last, yearMonth.atEndOfMonth())
                val days = firstDay.datesUntil(lastDay.plusDays(1)).toList()
                PersonReportMonth(
                    yearMonth = yearMonth,
                    contractTypes = setOf(type),
                    figures =
                        PersonReportFigures(
                            contractHours = hoursPerDay.multiply(days.count { it.isWorkingDay() }.toBigDecimal()),
                            cost =
                                monthlyCost
                                    .multiply(days.size.toBigDecimal())
                                    .divide(yearMonth.lengthOfMonth().toBigDecimal(), 10, RoundingMode.HALF_UP),
                        ),
                )
            }.toList()
    }

    private fun Iterable<BigDecimal>.sum(): BigDecimal = fold(BigDecimal.ZERO) { acc, cur -> acc + cur }

    private companion object {
        // Management contracts have no contract hours, they are counted as a 40 hour week
        const val MANAGEMENT_HOURS_PER_WEEK = 40
    }
}
