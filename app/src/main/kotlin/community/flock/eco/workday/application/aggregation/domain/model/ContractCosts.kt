package community.flock.eco.workday.application.aggregation.domain.model

import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.common.domain.model.countWorkDaysInMonth
import community.flock.eco.workday.application.common.domain.model.dateRange
import community.flock.eco.workday.application.common.domain.model.isWorkingDay
import community.flock.eco.workday.application.contract.domain.model.Contract
import community.flock.eco.workday.application.contract.domain.model.ContractPeriod
import community.flock.eco.workday.application.contract.domain.model.ExternalContract
import community.flock.eco.workday.application.contract.domain.model.InternalContract
import community.flock.eco.workday.application.contract.domain.model.ManagementContract
import community.flock.eco.workday.application.contract.domain.model.ServiceContract
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth

/**
 * The name the reports give the kind of a contract. These are the names of the classes the contracts
 * are stored with, which is what the reports have always shown; the API keeps returning them.
 */
val Contract.reportTypeName: String
    get() =
        when (this) {
            is InternalContract -> "ContractInternal"
            is ExternalContract -> "ContractExternal"
            is ManagementContract -> "ContractManagement"
            is ServiceContract -> "ContractService"
        }

/** Whether the assignment runs on [date]. */
fun Assignment.runsOn(date: LocalDate): Boolean = from <= date && (to?.let { it >= date } ?: true)

/** What the assignment brings in on a working day: a fifth of a week at its rate. */
fun Assignment.amountPerWorkingDay(): BigDecimal =
    (hourlyRate * hoursPerWeek)
        .toBigDecimal()
        .divide(BigDecimal.valueOf(5), 10, RoundingMode.HALF_UP)

/** What the contract costs on a working day of [month]. */
fun Contract.amountPerWorkingDay(month: YearMonth): BigDecimal =
    when (this) {
        is InternalContract ->
            monthlySalary
                .toBigDecimal()
                .divide(month.countWorkDaysInMonth().toBigDecimal(), 10, RoundingMode.HALF_UP)
        is ExternalContract ->
            (hourlyRate * hoursPerWeek)
                .toBigDecimal()
                .divide(BigDecimal.valueOf(5), 10, RoundingMode.HALF_UP)
        is ManagementContract ->
            monthlyFee
                .toBigDecimal()
                .divide(month.countWorkDaysInMonth().toBigDecimal(), 10, RoundingMode.HALF_UP)
        is ServiceContract ->
            monthlyCosts
                .toBigDecimal()
                .divide(month.countWorkDaysInMonth().toBigDecimal(), 10, RoundingMode.HALF_UP)
    }

// Management contracts have no contract hours, so their fee is spread over a 40 hour week
private val MANAGEMENT_HOURS_PER_DAY = BigDecimal.valueOf(8)

/**
 * What an hour of work costs under this contract: the external hourly rate, or the
 * monthly salary or fee spread over the contract hours of the month. Time not worked
 * for a client (leave, sickness, bench) is not part of it.
 */
fun Contract.costPerHour(yearMonth: YearMonth): BigDecimal =
    when (this) {
        is ExternalContract -> hourlyRate.toBigDecimal()
        is InternalContract ->
            if (hoursPerWeek <= 0) {
                BigDecimal.ZERO
            } else {
                amountPerWorkingDay(yearMonth)
                    .multiply(BigDecimal.valueOf(5))
                    .divide(hoursPerWeek.toBigDecimal(), 10, RoundingMode.HALF_UP)
            }
        is ManagementContract ->
            amountPerWorkingDay(yearMonth)
                .divide(MANAGEMENT_HOURS_PER_DAY, 10, RoundingMode.HALF_UP)
        is ServiceContract -> BigDecimal.ZERO
    }

/** The salary of the days the contract runs in [yearMonth]: the monthly salary by the share of those days. */
fun InternalContract.totalCostInPeriod(yearMonth: YearMonth): BigDecimal = monthlyAmountIn(yearMonth, monthlySalary)

fun ManagementContract.totalCostInPeriod(yearMonth: YearMonth): BigDecimal = monthlyAmountIn(yearMonth, monthlyFee)

fun ServiceContract.totalCostInPeriod(yearMonth: YearMonth): BigDecimal = monthlyAmountIn(yearMonth, monthlyCosts)

// The amount is added up once for each day, rather than multiplied, as it always was
private fun Contract.monthlyAmountIn(
    yearMonth: YearMonth,
    monthlyAmount: Double,
): BigDecimal =
    List(ContractPeriod.of(yearMonth).countDaysOf(this).toInt()) { monthlyAmount.toBigDecimal() }
        .sum()
        .divide(yearMonth.lengthOfMonth().toBigDecimal(), 10, RoundingMode.HALF_UP)

/**
 * What the contract costs between [from] and [to]: the salary or fee for the days it runs, or the hours
 * of an external contract at its rate. A service contract has no such costs; asking for them fails, as it
 * always did, and the reports only ask for the contracts of a person.
 */
fun Contract.totalCostsInPeriod(
    from: LocalDate,
    to: LocalDate,
): BigDecimal =
    when (this) {
        is InternalContract -> totalCostInPeriod(from, to, monthlySalary)
        is ExternalContract -> totalHoursInPeriod(from, to, hoursPerWeek).times(hourlyRate.toBigDecimal())
        is ManagementContract -> totalCostInPeriod(from, to, monthlyFee)
        is ServiceContract -> throw NotImplementedError("An operation is not implemented: Not yet implemented")
    }

/**
 * The contract hours between [from] and [to]: a fifth of the hours per week on each working day the
 * contract runs. A management contract has none; for a service contract it fails, as [totalCostsInPeriod] does.
 */
fun Contract.totalHoursInPeriod(
    from: LocalDate,
    to: LocalDate,
): BigDecimal =
    when (this) {
        is InternalContract -> totalHoursInPeriod(from, to, hoursPerWeek)
        is ExternalContract -> totalHoursInPeriod(from, to, hoursPerWeek)
        is ManagementContract -> BigDecimal(BigInteger.ZERO)
        is ServiceContract -> throw NotImplementedError("An operation is not implemented: Not yet implemented")
    }

fun Iterable<Contract>.sumHoursWithinAPeriod(
    from: LocalDate,
    to: LocalDate,
): Int =
    map { it.totalHoursInPeriod(from, to) }
        .sum()
        .toInt()

/*
 * The monthly amount for the days between from and to on which the contract runs. With several months
 * in play this is not the sum of the amount per month: the days are counted over all months together,
 * times the number of months, over the length of those months together. Kept as it was.
 */
private fun Contract.totalCostInPeriod(
    from: LocalDate,
    to: LocalDate,
    monthlyAmount: Double,
): BigDecimal {
    var monthLengthSum = 0
    val unionDateRange = dateRange(from, to).intersect(dateRangeUntilEndOfMonthOf(to).toSet())
    val yearMonthsInRange = unionDateRange.map { YearMonth.of(it.year, it.month) }.distinct()
    val daysInMonth =
        yearMonthsInRange.sumOf { yearMonth ->
            monthLengthSum += yearMonth.lengthOfMonth()
            unionDateRange
                .count { it.year == yearMonth.year && it.month == yearMonth.month }
                .toBigDecimal()
        }
    return if (daysInMonth.toDouble() == 0.0) {
        BigDecimal(BigInteger.ZERO)
    } else {
        daysInMonth
            .times(yearMonthsInRange.count().toBigDecimal())
            .times(monthlyAmount.toBigDecimal())
            .divide(monthLengthSum.toBigDecimal(), 10, RoundingMode.HALF_UP)
    }
}

private fun Contract.totalHoursInPeriod(
    from: LocalDate,
    to: LocalDate,
    hoursPerWeek: Int,
): BigDecimal {
    val hoursPerDay = hoursPerWeek.toBigDecimal().divide(BigDecimal("5.0"), 10, RoundingMode.HALF_UP)
    return dateRange(from, to)
        .intersect(dateRangeUntilEndOfMonthOf(to).toSet())
        .map { if (it.isWorkingDay()) hoursPerDay else BigDecimal("0.0") }
        .sum()
}

// The days of the contract; one without an end is taken to run until the end of the month of [to]
private fun Contract.dateRangeUntilEndOfMonthOf(to: LocalDate): List<LocalDate> =
    dateRange(
        this.from,
        this.to ?: LocalDate.of(to.year, to.month, to.month.length(to.isLeapYear)),
    )
