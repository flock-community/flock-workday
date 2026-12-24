package community.flock.eco.workday.application.aggregation.domain.services

import community.flock.eco.workday.application.aggregation.domain.model.AggregationClient
import community.flock.eco.workday.application.aggregation.domain.model.AggregationClientPersonAssignmentItem
import community.flock.eco.workday.application.aggregation.domain.model.AggregationClientPersonAssignmentOverview
import community.flock.eco.workday.application.aggregation.domain.model.AggregationClientPersonItem
import community.flock.eco.workday.application.aggregation.domain.model.AggregationClientPersonOverview
import community.flock.eco.workday.application.aggregation.domain.model.AggregationData
import community.flock.eco.workday.application.aggregation.domain.model.AggregationHackDay
import community.flock.eco.workday.application.aggregation.domain.model.AggregationIdentifier
import community.flock.eco.workday.application.aggregation.domain.model.AggregationLeaveDay
import community.flock.eco.workday.application.aggregation.domain.model.AggregationMonth
import community.flock.eco.workday.application.aggregation.domain.model.AggregationPerson
import community.flock.eco.workday.application.aggregation.domain.model.AggregationPersonClientRevenueItem
import community.flock.eco.workday.application.aggregation.domain.model.AggregationPersonClientRevenueOverview
import community.flock.eco.workday.application.aggregation.domain.model.Assignment
import community.flock.eco.workday.application.aggregation.domain.model.AverageOffDays
import community.flock.eco.workday.application.aggregation.domain.model.BudgetCategory
import community.flock.eco.workday.application.aggregation.domain.model.Contract
import community.flock.eco.workday.application.aggregation.domain.model.ContractType
import community.flock.eco.workday.application.aggregation.domain.model.ExternalContract
import community.flock.eco.workday.application.aggregation.domain.model.InternalContract
import community.flock.eco.workday.application.aggregation.domain.model.LeaveDay
import community.flock.eco.workday.application.aggregation.domain.model.LeaveDayType
import community.flock.eco.workday.application.aggregation.domain.model.ManagementContract
import community.flock.eco.workday.application.aggregation.domain.model.NonProductiveHours
import community.flock.eco.workday.application.aggregation.domain.model.Person
import community.flock.eco.workday.application.aggregation.domain.model.PersonAssignmentCompositeIdentifier
import community.flock.eco.workday.application.aggregation.domain.model.PersonHackdayDetails
import community.flock.eco.workday.application.aggregation.domain.model.PersonHolidayDetails
import community.flock.eco.workday.application.aggregation.domain.model.ServiceContract
import community.flock.eco.workday.application.aggregation.domain.model.WorkDay
import community.flock.eco.workday.application.aggregation.domain.model.amountPerWorkingDay
import community.flock.eco.workday.application.aggregation.domain.model.booking
import community.flock.eco.workday.application.aggregation.domain.model.calculateRevenue
import community.flock.eco.workday.application.aggregation.domain.model.costPerHour
import community.flock.eco.workday.application.aggregation.domain.model.holidayHours
import community.flock.eco.workday.application.aggregation.domain.model.isPerson
import community.flock.eco.workday.application.aggregation.domain.model.reportTypeName
import community.flock.eco.workday.application.aggregation.domain.model.runsOn
import community.flock.eco.workday.application.aggregation.domain.model.sickHours
import community.flock.eco.workday.application.aggregation.domain.model.sum
import community.flock.eco.workday.application.aggregation.domain.model.sumHoursWithinAPeriod
import community.flock.eco.workday.application.aggregation.domain.model.totalCostInPeriod
import community.flock.eco.workday.application.aggregation.domain.model.totalCostsInPeriod
import community.flock.eco.workday.application.aggregation.domain.model.totalHoursInPeriod
import community.flock.eco.workday.application.aggregation.domain.model.totalRevenueInPeriod
import community.flock.eco.workday.application.aggregation.domain.ports.ClientPort
import community.flock.eco.workday.application.aggregation.domain.ports.EventPort
import community.flock.eco.workday.application.aggregation.domain.ports.LeaveDayPort
import community.flock.eco.workday.application.aggregation.domain.ports.PersonPort
import community.flock.eco.workday.application.aggregation.domain.ports.SickDayPort
import community.flock.eco.workday.application.aggregation.domain.ports.UnassignedHoursPort
import community.flock.eco.workday.application.aggregation.domain.ports.WorkDayPort
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.ContractPeriod
import community.flock.eco.workday.application.common.domain.model.countWorkDaysInMonth
import community.flock.eco.workday.application.common.domain.model.countWorkDaysInPeriod
import community.flock.eco.workday.application.common.domain.model.dateRange
import community.flock.eco.workday.application.common.domain.model.isWorkingDay
import community.flock.eco.workday.application.common.domain.model.toDateRange
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.util.UUID

/**
 * The reports: totals per person, per month and per client, and the leave day and hack day reports.
 *
 * The figures are what they were when the reports worked on the stored contracts and days directly,
 * to the last digit. Where that takes something that looks odd, the code says so.
 */
class AggregationService(
    private val clientPort: ClientPort,
    private val dataService: AggregationDataService,
    private val averageOffDays: AverageOffDays,
    private val workDayPort: WorkDayPort,
    private val leaveDayPort: LeaveDayPort,
    private val sickDayPort: SickDayPort,
    private val eventPort: EventPort,
    private val personPort: PersonPort,
    private val unassignedHoursPort: UnassignedHoursPort,
) {
    /** The person with [uuid], if there is one. */
    fun findPerson(uuid: UUID): Person? = personPort.findByUuid(uuid)

    /** The person whose user has [userCode], if there is one. */
    fun findPersonByUserCode(userCode: String): Person? = personPort.findByUserCode(userCode)

    fun getHolidayDetailsMe(
        year: Int,
        person: Person,
    ): PersonHolidayDetails {
        val from = YearMonth.of(year, 1).atDay(1)
        val to = YearMonth.of(year, 12).atEndOfMonth()
        val period = ContractPeriod(from, to)
        val data = dataService.findAllData(from, to, person.uuid)
        return PersonHolidayDetails(
            name = person.getFullName(),
            holidayHoursFromContract =
                data.contract
                    .filterIsInstance<InternalContract>()
                    .map { it.leaveHoursIn(period) }
                    .sum(),
            plusHours =
                data.leaveDay
                    .filter { it.type == LeaveDayType.PLUSDAY }
                    .filter { it.status in setOf(ApprovalStatus.DONE, ApprovalStatus.APPROVED) }
                    .totalHoursInPeriod(from, to),
            holidayHoursDone =
                data.leaveDay
                    .filter { it.type == LeaveDayType.HOLIDAY }
                    .filter { it.status == ApprovalStatus.DONE }
                    .totalHoursInPeriod(from, to),
            holidayHoursApproved =
                data.leaveDay
                    .filter { it.type == LeaveDayType.HOLIDAY }
                    .filter { it.status == ApprovalStatus.APPROVED }
                    .totalHoursInPeriod(from, to),
            holidayHoursRequested =
                data.leaveDay
                    .filter { it.type == LeaveDayType.HOLIDAY }
                    .filter { it.status == ApprovalStatus.REQUESTED }
                    .totalHoursInPeriod(from, to),
        )
    }

    fun getHackdayDetailsMe(
        year: Int,
        person: Person,
    ): PersonHackdayDetails {
        val from = YearMonth.of(year, 1).atDay(1)
        val to = YearMonth.of(year, 12).atEndOfMonth()
        val period = ContractPeriod(from, to)
        val data = dataService.findAllData(from, to, person.uuid)
        val absences = eventPort.findAllByYearAndPerson(year, person.uuid)
        return PersonHackdayDetails(
            name = person.getFullName(),
            hackHoursFromContract =
                data.contract
                    .filterIsInstance<InternalContract>()
                    .map { it.hackHoursIn(period) }
                    .sum(),
            hackHoursUsed =
                data.eventDay
                    .filter { it.budgetCategory == BudgetCategory.HACK }
                    .sumOf { it.eventDay.hours }
                    .toBigDecimal(),
            holidayOnHackDayHours = absences.holidayHours(),
            sickOnHackDayHours = absences.sickHours(),
        )
    }

    fun leaveDayReport(year: Int): List<AggregationLeaveDay> {
        val from = YearMonth.of(year, 1).atDay(1)
        val to = YearMonth.of(year, 12).atEndOfMonth()
        val period = ContractPeriod(from, to)
        val all = dataService.findAllData(from, to)
        return all
            .allPersons()
            .map { person -> personLeaveDay(person, all, period, from, to) }
    }

    fun leaveDayReportMe(
        year: Int,
        person: Person,
    ): AggregationLeaveDay {
        val from = YearMonth.of(year, 1).atDay(1)
        val to = YearMonth.of(year, 12).atEndOfMonth()
        val period = ContractPeriod(from, to)
        val data = dataService.findAllData(from, to, person.uuid)
        return personLeaveDay(person, data, period, from, to)
    }

    private fun personLeaveDay(
        person: Person,
        data: AggregationData,
        period: ContractPeriod,
        from: LocalDate,
        to: LocalDate,
    ) = AggregationLeaveDay(
        name = person.getFullName(),
        contractHours =
            data.contract
                .filterIsInstance<InternalContract>()
                .filter { it.person isPerson person }
                .map { it.leaveHoursIn(period) }
                .sum(),
        plusHours =
            data.leaveDay
                .filter { it.type == LeaveDayType.PLUSDAY }
                .filter { it.person isPerson person }
                .totalHoursInPeriod(from, to),
        holidayHours =
            data.leaveDay
                .filter { it.type == LeaveDayType.HOLIDAY }
                .filter { it.person isPerson person }
                .totalHoursInPeriod(from, to),
        paidParentalLeaveHours =
            data.leaveDay
                .filter { it.person isPerson person }
                .filter { it.type == LeaveDayType.PAID_PARENTAL_LEAVE }
                .totalHoursInPeriod(from, to),
        unpaidParentalLeaveHours =
            data.leaveDay
                .filter { it.person isPerson person }
                .filter { it.type == LeaveDayType.UNPAID_PARENTAL_LEAVE }
                .totalHoursInPeriod(from, to),
        paidLeaveHours =
            data.leaveDay
                .filter { it.person isPerson person }
                .filter { it.type == LeaveDayType.PAID_LEAVE }
                .totalHoursInPeriod(from, to),
    )

    fun hackdayReport(
        year: Int,
        today: LocalDate = LocalDate.now(),
    ): List<AggregationHackDay> {
        val from = YearMonth.of(year, 1).atDay(1)
        val to = YearMonth.of(year, 12).atEndOfMonth()
        val period = ContractPeriod(from, to)
        val all = dataService.findAllData(from, to)
        val absencesByPerson = eventPort.findAllByYear(year).groupBy { it.personId }
        return all
            .allPersons()
            .map { person ->
                val absences = absencesByPerson[person.uuid].orEmpty()
                val upcomingAbsences = absences.filter { !it.date.isBefore(today) }
                val hackDays =
                    all.eventDay
                        .filter { it.budgetCategory == BudgetCategory.HACK }
                        .filter { it.eventDay.person isPerson person }
                        .map { it.eventDay }
                AggregationHackDay(
                    name = person.getFullName(),
                    contractHours =
                        all.contract
                            .filterIsInstance<InternalContract>()
                            .filter { it.person isPerson person }
                            .map { it.hackHoursIn(period) }
                            .sum(),
                    usedHours = hackDays.sumOf { it.hours }.toBigDecimal(),
                    holidayOnHackDayHours = absences.holidayHours(),
                    sickOnHackDayHours = absences.sickHours(),
                    upcomingUsedHours =
                        hackDays
                            .flatMap {
                                it
                                    .booking()
                                    .hoursPerDay()
                                    .filterKeys { date -> !date.isBefore(today) }
                                    .values
                            }.sum(),
                    upcomingHolidayOnHackDayHours = upcomingAbsences.holidayHours(),
                    upcomingSickOnHackDayHours = upcomingAbsences.sickHours(),
                )
            }
    }

    /**
     * Revenue and cost per client, based on the hours registered on work days in the period.
     * Revenue is hours times the assignment's hourly rate, cost is hours times the
     * person's cost per hour on that day (see [costPerHour]).
     */
    fun totalPerClient(
        from: LocalDate,
        to: LocalDate,
    ): List<AggregationClient> {
        val all = dataService.findAllData(from, to)
        val contractsPerPerson = all.contract.groupBy { it.person?.uuid }
        val workDaysPerClient =
            all.workDay
                .filter { it.status != ApprovalStatus.REJECTED }
                .groupBy { it.assignment.client.code }
        return clientPort
            .findAll()
            .map { client ->
                val hoursPerWorkDay =
                    workDaysPerClient[client.code]
                        .orEmpty()
                        .map { it to it.booking().hoursPerDayInPeriod(maxOf(from, it.from), minOf(to, it.to)) }
                AggregationClient(
                    name = client.name,
                    revenueGross =
                        hoursPerWorkDay
                            .map { (workDay, hours) -> hours.calculateRevenue(workDay.assignment.hourlyRate) }
                            .sum(),
                    cost =
                        hoursPerWorkDay
                            .flatMap { (workDay, hours) ->
                                val contracts = contractsPerPerson[workDay.assignment.person.uuid].orEmpty()
                                hours.map { (date, hour) ->
                                    contracts
                                        .filter { it.runsOn(date) }
                                        .map { it.costPerHour(YearMonth.from(date)) }
                                        .sum()
                                        .multiply(hour)
                                }
                            }.sum(),
                )
            }
    }

    fun totalPerPerson(
        from: LocalDate,
        to: LocalDate,
        person: Person,
    ): AggregationPerson {
        val allData = dataService.findAllData(from, to, person.uuid)
        val totalWorkDays = countWorkDaysInPeriod(from, to)
        return AggregationPerson(
            id = person.uuid,
            name = person.getFullName(),
            contractTypes =
                allData.contract
                    .map { it.reportTypeName }
                    .toSet(),
            sickDays =
                allData.sickDay
                    .map { it.booking() }
                    .totalHoursInPeriod(from, to),
            workDays =
                allData.workDay
                    .map { it.booking() }
                    .totalHoursInPeriod(from, to),
            assignment =
                allData.assignment
                    .toMapWorkingDay(from, to)
                    .values
                    .flatten()
                    .fold(0) { acc, cur -> acc + cur.hoursPerWeek }
                    .div(5),
            event =
                allData.eventDay
                    .map { it.eventDay.booking().totalHoursInPeriod(from, to) }
                    .sum()
                    .toInt(),
            total =
                allData.contract
                    .sumHoursWithinAPeriod(from, to),
            leaveDayUsed =
                allData.leaveDay
                    .filter { it.type == LeaveDayType.HOLIDAY }
                    .totalHoursInPeriod(from, to),
            leaveDayBalance =
                allData.contract
                    .filterIsInstance<InternalContract>()
                    .mapWorkingDay(from, to)
                    .map { BigDecimal(it.hoursPerWeek * 24 * 8) }
                    .sum()
                    .divide(BigDecimal(totalWorkDays * 40), 10, RoundingMode.HALF_UP),
            paidLeaveHours =
                allData.leaveDay
                    .filter { it.type == LeaveDayType.PAID_LEAVE }
                    .totalHoursInPeriod(from, to),
            paidParentalLeaveUsed =
                allData.leaveDay
                    .filter { it.type == LeaveDayType.PAID_PARENTAL_LEAVE }
                    .totalHoursInPeriod(from, to),
            unpaidParentalLeaveUsed =
                allData.leaveDay
                    .filter { it.type == LeaveDayType.UNPAID_PARENTAL_LEAVE }
                    .totalHoursInPeriod(from, to),
            unassignedHours =
                allData.unassignedHours
                    .map { it.booking() }
                    .totalHoursInPeriod(from, to),
        )
    }

    fun totalPerPerson(yearMonth: YearMonth) = totalPerPerson(yearMonth.atDay(1), yearMonth.atEndOfMonth())

    fun totalPerPerson(
        from: LocalDate,
        to: LocalDate,
    ): List<AggregationPerson> {
        val all = dataService.findAllData(from, to)
        val totalWorkDays = countWorkDaysInPeriod(from, to)
        // The same for every person, so worked out once; only when there is someone to report on
        val revenueOverview by lazy { personClientRevenueOverview(all.workDay, from, to) }
        return all
            .allPersons()
            .sortedBy { it.lastname }
            .map { person ->
                AggregationPerson(
                    id = person.uuid,
                    name = person.getFullName(),
                    contractTypes =
                        all.contract
                            .filter { it.person isPerson person }
                            .map { it.reportTypeName }
                            .toSet(),
                    sickDays =
                        all.sickDay
                            .filter { it.person isPerson person }
                            .map { it.booking() }
                            .totalHoursInPeriod(from, to),
                    workDays =
                        all.workDay
                            .filter { it.assignment.person isPerson person }
                            .map { it.booking() }
                            .totalHoursInPeriod(from, to),
                    assignment =
                        all.assignment
                            .filter { it.person isPerson person }
                            .toMapWorkingDay(from, to)
                            .values
                            .flatten()
                            .fold(0) { acc, cur -> acc + cur.hoursPerWeek }
                            .div(5),
                    event =
                        all.eventDay
                            .filter { it.eventDay.person isPerson person }
                            .map { it.eventDay.booking().totalHoursInPeriod(from, to) }
                            .sum()
                            .toInt(),
                    total =
                        all.contract
                            .filter { it.person isPerson person }
                            .sumHoursWithinAPeriod(from, to),
                    leaveDayUsed =
                        all.leaveDay
                            .filter { it.type == LeaveDayType.HOLIDAY }
                            .filter { it.person isPerson person }
                            .totalHoursInPeriod(from, to),
                    leaveDayBalance =
                        all.contract
                            .filter { it.person isPerson person }
                            .filterIsInstance<InternalContract>()
                            .mapWorkingDay(from, to)
                            .map { BigDecimal(it.hoursPerWeek * 24 * 8) }
                            .sum()
                            .divide(BigDecimal(totalWorkDays * 40), 10, RoundingMode.HALF_UP),
                    paidLeaveHours =
                        all.leaveDay
                            .filter { it.type == LeaveDayType.PAID_LEAVE }
                            .filter { it.person isPerson person }
                            .totalHoursInPeriod(from, to),
                    paidParentalLeaveUsed =
                        all.leaveDay
                            .filter { it.type == LeaveDayType.PAID_PARENTAL_LEAVE }
                            .filter { it.person isPerson person }
                            .totalHoursInPeriod(from, to),
                    unpaidParentalLeaveUsed =
                        all.leaveDay
                            .filter { it.type == LeaveDayType.UNPAID_PARENTAL_LEAVE }
                            .filter { it.person isPerson person }
                            .totalHoursInPeriod(from, to),
                    unassignedHours =
                        all.unassignedHours
                            .filter { it.person isPerson person }
                            .map { it.booking() }
                            .totalHoursInPeriod(from, to),
                    revenue =
                        revenueOverview
                            .filter { it.key.id == person.internalId.toString() }
                            .values
                            .firstOrNull(),
                    cost =
                        all.contract
                            .filter { it.person isPerson person }
                            .map { it.totalCostsInPeriod(from, to) }
                            .sum(),
                )
            }
    }

    fun totalPerMonth(yearMonth: YearMonth): List<AggregationMonth> = totalPerMonth(yearMonth.atDay(1), yearMonth.atEndOfMonth())

    fun totalPerMonth(
        from: LocalDate,
        to: LocalDate,
    ): List<AggregationMonth> {
        val all = dataService.findAllData(from, to)
        val months =
            (0..ChronoUnit.MONTHS.between(from, to))
                .map { from.plusMonths(it) }
                .map { YearMonth.from(it) }
        val externalContractsPerPerson =
            all.contract
                .filterIsInstance<ExternalContract>()
                .filter { it.billable }
                .groupBy { it.person.uuid }
        // The hours of a work day spread evenly over all its days, worked out once for all months
        val evenHoursPerWorkDay = all.workDay.map { it to it.booking().hoursPerDay() }

        return months
            .map { yearMonth ->
                val monthPeriod = ContractPeriod.of(yearMonth)
                // The kinds of contract someone is counted under in this month, worked out once per person
                val contractTypesPerPerson = mutableMapOf<UUID, Set<ContractType>>()

                fun contractTypes(person: Person): Set<ContractType> =
                    contractTypesPerPerson.getOrPut(person.uuid) {
                        all.contract
                            .filter {
                                (it is InternalContract && it.billable) || (it is ExternalContract && it.billable) ||
                                    it is ManagementContract
                            }.filter { it.person isPerson person }
                            .filter { monthPeriod.countDaysOf(it.from, it.to) > 0 }
                            .map { it.type }
                            .toSet()
                    }

                AggregationMonth(
                    yearMonth = yearMonth.toString(),
                    countContractInternal =
                        all.contract
                            .filterIsInstance<InternalContract>()
                            .filter { monthPeriod.countDaysOf(it.from, it.to) > 0 }
                            .filter { it.billable }
                            .distinctBy { it.person.internalId }
                            .count(),
                    countContractExternal =
                        all.contract
                            .filterIsInstance<ExternalContract>()
                            .filter { it.billable }
                            .filter { monthPeriod.countDaysOf(it.from, it.to) > 0 }
                            .distinctBy { it.person.internalId }
                            .count(),
                    countContractManagement =
                        all.contract
                            .filterIsInstance<ManagementContract>()
                            .filter { monthPeriod.countDaysOf(it.from, it.to) > 0 }
                            .distinctBy { it.person.internalId }
                            .count(),
                    forecastRevenueGross =
                        all.assignment
                            .mapWorkingDay(yearMonth)
                            .sumAmount(),
                    forecastRevenueNet =
                        all.assignment
                            .mapWorkingDay(yearMonth)
                            .sumAmount()
                            .multiply(netRevenueFactor(from, to)),
                    forecastHoursGross =
                        all.assignment
                            .mapWorkingDay(yearMonth)
                            .sumAssignmentHoursPerWeek()
                            .divide(yearMonth.countWorkDaysInMonth().times(5).toBigDecimal(), 10, RoundingMode.HALF_UP),
                    actualRevenue =
                        all.workDay
                            .map { it.totalRevenueInPeriod(yearMonth) }
                            .sum(),
                    actualRevenueInternal =
                        all.workDay
                            .filter { contractTypes(it.assignment.person).contains(ContractType.INTERNAL) }
                            .map { it.totalRevenueInPeriod(yearMonth) }
                            .sum(),
                    actualRevenueExternal =
                        all.workDay
                            .filter { contractTypes(it.assignment.person).contains(ContractType.EXTERNAL) }
                            .map { it.totalRevenueInPeriod(yearMonth) }
                            .sum(),
                    actualRevenueManagement =
                        all.workDay
                            .filter { contractTypes(it.assignment.person).contains(ContractType.MANAGEMENT) }
                            .map { it.totalRevenueInPeriod(yearMonth) }
                            .sum(),
                    // The hours of the even spread here, where the revenue above takes the spread over working days
                    actualHours =
                        all.workDay
                            .map { it.booking().totalHoursInPeriod(yearMonth) }
                            .sum()
                            .divide(yearMonth.countWorkDaysInMonth().toBigDecimal(), 10, RoundingMode.HALF_UP),
                    actualCostContractInternal =
                        all.contract
                            .filterIsInstance<InternalContract>()
                            .map { it.totalCostInPeriod(yearMonth) }
                            .sum(),
                    // For each day of the month, each billable external contract that runs on it, times the
                    // hours of each work day of that person on it. With two such contracts at once the hours
                    // are paid twice.
                    actualCostContractExternal =
                        yearMonth
                            .toDateRange()
                            .flatMap { date ->
                                evenHoursPerWorkDay
                                    .filter { (workDay) -> workDay.from <= date && workDay.to >= date }
                                    .flatMap { (workDay, hours) ->
                                        externalContractsPerPerson[workDay.assignment.person.uuid]
                                            .orEmpty()
                                            .filter { it.runsOn(date) }
                                            .map { it.hourlyRate.toBigDecimal() * hours.getValue(date) }
                                    }
                            }.sum(),
                    actualCostContractManagement =
                        all.contract
                            .filterIsInstance<ManagementContract>()
                            .map { it.totalCostInPeriod(yearMonth) }
                            .sum(),
                    actualCostContractService =
                        all.contract
                            .filterIsInstance<ServiceContract>()
                            .map { it.totalCostInPeriod(yearMonth) }
                            .sum(),
                )
            }
    }

    fun clientPersonHourOverview(
        from: LocalDate,
        to: LocalDate,
    ): List<AggregationClientPersonOverview> =
        workDayPort
            .findAllActive(from, to)
            .groupBy { it.assignment.client.code }
            .values
            .map { workDays ->
                val client = workDays.first().assignment.client
                val clientPersonItems =
                    workDays
                        .map { workDay ->
                            val person =
                                AggregationIdentifier(
                                    id =
                                        workDay.assignment.person.internalId
                                            .toString(),
                                    name = workDay.assignment.person.getFullName(),
                                )
                            val workingHoursPerDay =
                                workDay
                                    .booking()
                                    .hoursPerDayInPeriod(from, to)
                                    .map { it.value.toFloat() }

                            AggregationClientPersonItem(
                                person = person,
                                hours = workingHoursPerDay,
                                total = workingHoursPerDay.sum(),
                            )
                        }.groupBy { it.person }
                        .map { (person, values) ->
                            val hours = values.map { it.hours }.sumAtIndex()
                            AggregationClientPersonItem(
                                person = person,
                                hours = hours,
                                total = hours.sum(),
                            )
                        }
                AggregationClientPersonOverview(
                    client = AggregationIdentifier(id = client.internalId.toString(), name = client.name),
                    aggregationPerson = clientPersonItems,
                    totals =
                        clientPersonItems
                            .map { it.hours }
                            .sumAtIndex(),
                )
            }

    // The person is named by uuid here, and by number in [clientPersonHourOverview]. Kept as it was.
    fun clientPersonAssignmentHourOverview(
        from: LocalDate,
        to: LocalDate,
    ): List<AggregationClientPersonAssignmentOverview> =
        workDayPort
            .findAllActive(from, to)
            .groupBy { it.assignment.client.code }
            .values
            .map { workDays ->
                val client = workDays.first().assignment.client
                val clientPersonAssignmentItems =
                    workDays
                        .map { workDay ->
                            val person =
                                AggregationIdentifier(
                                    id =
                                        workDay.assignment.person.uuid
                                            .toString(),
                                    name = workDay.assignment.person.getFullName(),
                                )
                            val workingHoursPerDay =
                                workDay
                                    .booking()
                                    .hoursPerDayInPeriod(from, to)
                                    .map { it.value.toFloat() }

                            val assignment =
                                AggregationIdentifier(
                                    id = workDay.assignment.internalId.toString(),
                                    name = workDay.assignment.role ?: "Unknown",
                                )

                            AggregationClientPersonAssignmentItem(
                                person = person,
                                assignment = assignment,
                                hours = workingHoursPerDay,
                                total = workingHoursPerDay.sum(),
                            )
                        }.groupBy { PersonAssignmentCompositeIdentifier(it.person, it.assignment) }
                        .map { (key, values) ->
                            val hours = values.map { it.hours }.sumAtIndex()
                            AggregationClientPersonAssignmentItem(
                                person = key.person,
                                assignment = key.assignment,
                                hours = hours,
                                total = hours.sum(),
                            )
                        }.sortedBy { it.person.name }
                AggregationClientPersonAssignmentOverview(
                    client = AggregationIdentifier(id = client.internalId.toString(), name = client.name),
                    aggregationPersonAssignment = clientPersonAssignmentItems,
                    totals =
                        clientPersonAssignmentItems
                            .map { it.hours }
                            .sumAtIndex(),
                )
            }.sortedBy { it.client.name }

    /** Per person, named by number, the revenue of the hours of [workDays] between [from] and [to] for each client. */
    fun personClientRevenueOverview(
        workDays: Iterable<WorkDay>,
        from: LocalDate,
        to: LocalDate,
    ): MutableMap<AggregationIdentifier, AggregationPersonClientRevenueOverview> {
        val revenueOverviewPerPerson = mutableMapOf<AggregationIdentifier, AggregationPersonClientRevenueOverview>()
        workDays
            .groupBy { it.assignment.person.uuid }
            .values
            .forEach { values ->
                val person = values.first().assignment.person
                val personIdentifier =
                    AggregationIdentifier(
                        id = person.internalId.toString(),
                        name = person.getFullName(),
                    )
                val companyOverviews =
                    values
                        .groupBy { it.assignment.client.code }
                        .values
                        .map { workdays ->
                            val client = workdays.first().assignment.client
                            var revenueTotal = BigDecimal(BigInteger.ZERO)
                            workdays.forEach { workDay ->
                                revenueTotal = revenueTotal.plus(workDay.totalRevenueInPeriod(from, to))
                            }
                            AggregationPersonClientRevenueItem(
                                client =
                                    AggregationIdentifier(
                                        id = client.internalId.toString(),
                                        name = client.name,
                                    ),
                                revenue = revenueTotal,
                            )
                        }
                revenueOverviewPerPerson[personIdentifier] =
                    AggregationPersonClientRevenueOverview(
                        clients = companyOverviews,
                        total =
                            companyOverviews
                                .map { it.revenue }
                                .sum(),
                    )
            }
        return revenueOverviewPerPerson
    }

    fun personNonProductiveHoursPerDay(
        person: Person,
        from: LocalDate,
        to: LocalDate,
    ): List<NonProductiveHours> {
        val leaveDayData = leaveDayPort.findAllActiveByPerson(from, to, person.uuid)

        fun leaveHours(type: LeaveDayType) =
            leaveDayData
                .filter { it.type == type }
                .map { it.booking().hoursPerDayInPeriod(from, to) }
                .fold(emptyMap<LocalDate, BigDecimal>()) { acc, item -> acc.merge(item) }
        val holidays = leaveHours(LeaveDayType.HOLIDAY)
        val sickdays =
            sickDayPort
                .findAllActiveByPerson(from, to, person.uuid)
                .map { it.booking().hoursPerDayInPeriod(from, to) }
                .fold(emptyMap<LocalDate, BigDecimal>()) { acc, item -> acc.merge(item) }
        val paidParentalLeave = leaveHours(LeaveDayType.PAID_PARENTAL_LEAVE)
        val unpaidParentalLeave = leaveHours(LeaveDayType.UNPAID_PARENTAL_LEAVE)
        val paidLeave = leaveHours(LeaveDayType.PAID_LEAVE)
        val unassigned =
            unassignedHoursPort
                .findAllActiveByPerson(from, to, person.uuid)
                .map { it.booking().hoursPerDayInPeriod(from, to) }
                .fold(emptyMap<LocalDate, BigDecimal>()) { acc, item -> acc.merge(item) }

        return from
            .datesUntil(to.plusDays(1))
            .toList()
            .sorted()
            .map { date ->
                NonProductiveHours(
                    sickHours = sickdays[date]?.toDouble() ?: 0.0,
                    holidayHours = holidays[date]?.toDouble() ?: 0.0,
                    paidParentalLeaveHours = paidParentalLeave[date]?.toDouble() ?: 0.0,
                    unpaidParentalLeaveHours = unpaidParentalLeave[date]?.toDouble() ?: 0.0,
                    paidLeaveHours = paidLeave[date]?.toDouble() ?: 0.0,
                    unassignedHours = unassigned[date]?.toDouble() ?: 0.0,
                )
            }
    }

    /** The share of the revenue that is left after the days off of an average year, counted over the working days between [from] and [to]. */
    fun netRevenueFactor(
        from: LocalDate,
        to: LocalDate,
    ): BigDecimal {
        val totalOffDays = averageOffDays.total().toBigDecimal()
        val totalWorkDays = countWorkDaysInPeriod(from, to).toBigDecimal()
        return BigDecimal.ONE - totalOffDays.divide(totalWorkDays, 10, RoundingMode.HALF_UP)
    }

    private fun Map<LocalDate, BigDecimal>.merge(other: Map<LocalDate, BigDecimal>): Map<LocalDate, BigDecimal> =
        (this.keys + other.keys).associateWith { date ->
            this.getOrDefault(date, BigDecimal.ZERO) + other.getOrDefault(date, BigDecimal.ZERO)
        }

    private fun Iterable<Iterable<Float>>.sumAtIndex() =
        this
            .reduce { acc, cur ->
                acc.zip(cur) { a, b -> a + b }
            }.toList()

    private fun List<LeaveDay>.totalHoursInPeriod(
        from: LocalDate,
        to: LocalDate,
    ): BigDecimal = map { it.booking() }.totalHoursInPeriod(from, to)

    // The assignments that run on each working day between from and to
    private fun List<Assignment>.toMapWorkingDay(
        from: LocalDate,
        to: LocalDate,
    ) = dateRange(from, to)
        .filter { it.isWorkingDay() }
        .associateWith { date -> filter { it.runsOn(date) } }

    // The contracts once for each working day between from and to they run on
    private fun <T : Contract> List<T>.mapWorkingDay(
        from: LocalDate,
        to: LocalDate,
    ) = dateRange(from, to)
        .filter { it.isWorkingDay() }
        .flatMap { date -> filter { it.runsOn(date) } }

    // The assignments once for each working day of the month they run on
    private fun List<Assignment>.mapWorkingDay(yearMonth: YearMonth) =
        yearMonth
            .toDateRange()
            .filter { it.isWorkingDay() }
            .flatMap { date -> filter { it.runsOn(date) } }

    private fun Iterable<Assignment>.sumAmount() = fold(BigDecimal.ZERO) { acc, cur -> acc + cur.amountPerWorkingDay() }

    private fun Iterable<Assignment>.sumAssignmentHoursPerWeek() =
        fold(BigDecimal.ZERO) { acc, cur -> acc + cur.hoursPerWeek.toBigDecimal() }
}
