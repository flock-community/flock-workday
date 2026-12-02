package community.flock.eco.workday.application.contract.domain.model

import community.flock.eco.workday.application.person.domain.model.Person
import java.math.BigDecimal
import java.time.LocalDate

/**
 * An agreement that runs from [from] up to and including [to] (open-ended when null). The
 * kinds differ in what is agreed: a salary, an hourly rate, a management fee or the costs
 * of a service.
 */
sealed interface Contract {
    val internalId: Long
    val code: String
    val from: LocalDate
    val to: LocalDate?

    /** The person the contract is with; a [ServiceContract] has none. */
    val person: Person?
    val type: ContractType
}

/** The employment of a person: a monthly salary for [hoursPerWeek] hours, with yearly budgets. */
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
    val trainingTimeBudget: Int,
    val trainingMoneyBudget: BigDecimal,
) : Contract {
    override val type: ContractType get() = ContractType.INTERNAL
}

/** A person hired for [hoursPerWeek] hours a week at [hourlyRate]. */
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

/** A person who manages for a fixed [monthlyFee]. */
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

/** A service the organisation pays [monthlyCosts] for; not tied to a person. */
data class ServiceContract(
    override val internalId: Long,
    override val code: String,
    override val from: LocalDate,
    override val to: LocalDate?,
    val monthlyCosts: Double,
    val description: String,
) : Contract {
    override val person: Person? get() = null
    override val type: ContractType get() = ContractType.SERVICE
}
