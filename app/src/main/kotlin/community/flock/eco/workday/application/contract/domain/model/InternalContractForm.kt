package community.flock.eco.workday.application.contract.domain.model

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class InternalContractForm(
    val personId: UUID,
    val monthlySalary: Double,
    val hoursPerWeek: Int,
    val from: LocalDate,
    val to: LocalDate?,
    val holidayHours: Int,
    val hackTimeBudget: Int,
    val billable: Boolean,
    val trainingTimeBudget: Int = 0,
    val trainingMoneyBudget: BigDecimal = BigDecimal.ZERO,
)
