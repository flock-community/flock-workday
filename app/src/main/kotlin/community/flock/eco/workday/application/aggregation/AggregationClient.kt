package community.flock.eco.workday.application.aggregation

import java.math.BigDecimal

data class AggregationClient(
    val name: String,
    val revenueGross: BigDecimal,
    val cost: BigDecimal,
)

data class AggregationIdentifier(
    val id: String,
    val name: String,
)
