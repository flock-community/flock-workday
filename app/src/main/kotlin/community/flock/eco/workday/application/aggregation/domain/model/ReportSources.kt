package community.flock.eco.workday.application.aggregation.domain.model

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.ContractPeriod
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

/*
 * What the reports are made of, as the aggregation slice knows it. These are its own views of the
 * persons, clients, assignments, contracts, work, leave and sick days and event attendances of the
 * other slices; the adapters of the aggregation slice translate those into these.
 */

/** A person the reports are about. */
data class Person(
    val internalId: Long,
    val uuid: UUID,
    val firstname: String,
    val lastname: String,
    val active: Boolean,
) {
    fun getFullName(): String = "$firstname $lastname"
}

data class Client(
    val internalId: Long,
    val code: String,
    val name: String,
)

/** The work [person] does for [client] from [from] up to and including [to] (open-ended when null). */
data class Assignment(
    val internalId: Long,
    val code: String,
    val role: String?,
    val from: LocalDate,
    val to: LocalDate?,
    val hourlyRate: Double,
    val hoursPerWeek: Int,
    val client: Client,
    val person: Person,
)

enum class ContractType {
    INTERNAL,
    EXTERNAL,
    MANAGEMENT,
    SERVICE,
}

/** A contract from [from] up to and including [to] (open-ended when null). */
sealed interface Contract {
    val internalId: Long
    val code: String
    val from: LocalDate
    val to: LocalDate?

    /** The person the contract is with; a [ServiceContract] has none. */
    val person: Person?
    val type: ContractType

    /** Whether the contract runs on [date]. */
    fun runsOn(date: LocalDate): Boolean = from <= date && (to?.let { it >= date } ?: true)
}

data class InternalContract(
    override val internalId: Long,
    override val code: String,
    override val from: LocalDate,
    override val to: LocalDate?,
    override val person: Person,
    val monthlySalary: Double,
    val hoursPerWeek: Int,
    val holidayHours: Int,
    val hackTimeBudget: Int,
    val billable: Boolean,
) : Contract {
    override val type: ContractType get() = ContractType.INTERNAL

    /** The leave hours of the contract for the days it runs in [period]: its yearly hours by the share of those days. */
    fun leaveHoursIn(period: ContractPeriod): BigDecimal = period.shareOf(holidayHours.toBigDecimal(), from, to)

    /** The hack hours of the contract for the days it runs in [period]: its yearly budget by the share of those days. */
    fun hackHoursIn(period: ContractPeriod): BigDecimal = period.shareOf(hackTimeBudget.toBigDecimal(), from, to)
}

data class ExternalContract(
    override val internalId: Long,
    override val code: String,
    override val from: LocalDate,
    override val to: LocalDate?,
    override val person: Person,
    val hourlyRate: Double,
    val hoursPerWeek: Int,
    val billable: Boolean,
) : Contract {
    override val type: ContractType get() = ContractType.EXTERNAL
}

data class ManagementContract(
    override val internalId: Long,
    override val code: String,
    override val from: LocalDate,
    override val to: LocalDate?,
    override val person: Person,
    val monthlyFee: Double,
) : Contract {
    override val type: ContractType get() = ContractType.MANAGEMENT
}

data class ServiceContract(
    override val internalId: Long,
    override val code: String,
    override val from: LocalDate,
    override val to: LocalDate?,
    val monthlyCosts: Double,
) : Contract {
    override val person: Person? get() = null
    override val type: ContractType get() = ContractType.SERVICE
}

/** Hours worked on [assignment]: [hours] in total, with the hours of each day in [days] when they were filled in. */
data class WorkDay(
    val code: String,
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
    val assignment: Assignment,
    val status: ApprovalStatus,
)

enum class LeaveDayType {
    HOLIDAY,
    PLUSDAY,
    PAID_PARENTAL_LEAVE,
    UNPAID_PARENTAL_LEAVE,
    PAID_LEAVE,
}

data class LeaveDay(
    val code: String,
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
    val type: LeaveDayType,
    val status: ApprovalStatus,
    val person: Person,
)

/** Sickness; every sick day that was saved has a person, a period and a status, but the database does not require them. */
data class SickDay(
    val code: String,
    val from: LocalDate?,
    val to: LocalDate?,
    val hours: Double,
    val days: List<Double>?,
    val status: ApprovalStatus?,
    val person: Person?,
)

/** Hours of [person] that went to no assignment and are no leave, sickness or event either. */
data class UnassignedHours(
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
    val person: Person,
)

/** The yearly budget an event attendance counts against. */
enum class BudgetCategory {
    HACK,
    TRAINING,
}

/** The attendance of [person] at an event: [hours] in total, with the hours of each day of the event in [days]. */
data class EventDay(
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
    val person: Person,
)

/** An attendance at an event, with [budgetCategory] the budget it counts against, if any. */
data class EventAttendance(
    val eventDay: EventDay,
    val budgetCategory: BudgetCategory?,
)

/** A hack day [personId] missed on [date] through holiday or sickness; it still costs hack budget. */
data class HackDayAbsence(
    val date: LocalDate,
    val personId: UUID,
    val holidayHours: BigDecimal,
    val sickHours: BigDecimal,
)

fun Iterable<HackDayAbsence>.holidayHours(): BigDecimal = fold(BigDecimal.ZERO) { acc, it -> acc + it.holidayHours }

fun Iterable<HackDayAbsence>.sickHours(): BigDecimal = fold(BigDecimal.ZERO) { acc, it -> acc + it.sickHours }
