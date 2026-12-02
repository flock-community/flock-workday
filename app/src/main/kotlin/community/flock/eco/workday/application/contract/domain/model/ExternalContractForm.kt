package community.flock.eco.workday.application.contract.domain.model

import java.time.LocalDate
import java.util.UUID

data class ExternalContractForm(
    val personId: UUID,
    val hourlyRate: Double,
    val hoursPerWeek: Int,
    val from: LocalDate,
    val to: LocalDate?,
    val billable: Boolean,
)
