package community.flock.eco.workday.application.person.domain.model

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import java.time.LocalDate
import java.util.UUID

/** Who a figure of the person report is of. */
data class ReportPerson(
    val uuid: UUID,
    val firstname: String,
    val lastname: String,
    val active: Boolean,
) {
    fun getFullName(): String = "$firstname $lastname"
}

/** The kind of contract someone was under in a month of the person report. */
enum class ReportContractType {
    INTERNAL,
    EXTERNAL,
    MANAGEMENT,
    SERVICE,
}

/** A contract as the person report knows it, from [from] up to and including [to] (open-ended when null). */
sealed interface ReportContract {
    /** The person the contract is with; a [ReportServiceContract] has none. */
    val person: ReportPerson?
    val from: LocalDate
    val to: LocalDate?
    val type: ReportContractType

    /** Whether the contract runs on [date]. */
    fun runsOn(date: LocalDate): Boolean = from <= date && (to?.let { it >= date } ?: true)
}

data class ReportInternalContract(
    override val person: ReportPerson?,
    override val from: LocalDate,
    override val to: LocalDate?,
    val hoursPerWeek: Int,
    val monthlySalary: Double,
) : ReportContract {
    override val type get() = ReportContractType.INTERNAL
}

data class ReportExternalContract(
    override val person: ReportPerson?,
    override val from: LocalDate,
    override val to: LocalDate?,
    val hoursPerWeek: Int,
    val hourlyRate: Double,
) : ReportContract {
    override val type get() = ReportContractType.EXTERNAL
}

data class ReportManagementContract(
    override val person: ReportPerson?,
    override val from: LocalDate,
    override val to: LocalDate?,
    val monthlyFee: Double,
) : ReportContract {
    override val type get() = ReportContractType.MANAGEMENT
}

data class ReportServiceContract(
    override val person: ReportPerson?,
    override val from: LocalDate,
    override val to: LocalDate?,
) : ReportContract {
    override val type get() = ReportContractType.SERVICE
}

/** Hours worked by [person] on an assignment at [hourlyRate], as the person report knows them. */
data class ReportWorkDay(
    val person: ReportPerson,
    val hourlyRate: Double,
    val status: ApprovalStatus,
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
)

/** Sickness as the person report knows it; the person, period and status may be missing. */
data class ReportSickDay(
    val code: String,
    val person: ReportPerson?,
    val status: ApprovalStatus?,
    val from: LocalDate?,
    val to: LocalDate?,
    val hours: Double,
    val days: List<Double>?,
)

/** The kind of leave, as the person report tells them apart. */
enum class ReportLeaveType {
    HOLIDAY,
    PLUSDAY,
    PAID_PARENTAL_LEAVE,
    UNPAID_PARENTAL_LEAVE,
    PAID_LEAVE,
}

/** Leave as the person report knows it. */
data class ReportLeaveDay(
    val person: ReportPerson,
    val type: ReportLeaveType,
    val status: ApprovalStatus,
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
)

/** Someone's attendance at an event, as the person report knows it. */
data class ReportAttendance(
    val person: ReportPerson,
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
)
