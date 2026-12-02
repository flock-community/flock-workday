package community.flock.eco.workday.application.contract.domain.model

import java.time.LocalDate

data class ServiceContractForm(
    val monthlyCosts: Double,
    val description: String,
    val from: LocalDate,
    val to: LocalDate?,
)
