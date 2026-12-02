package community.flock.eco.workday.application.contract.domain.model

import java.time.LocalDate
import java.util.UUID

data class ManagementContractForm(
    val personId: UUID,
    val monthlyFee: Double,
    val from: LocalDate,
    val to: LocalDate?,
)
