package community.flock.eco.workday.application.email.domain.model

import java.math.BigDecimal
import java.util.UUID

/** The hours of the work days of a person in a period. */
data class PersonWorkDayHours(
    val personUuid: UUID,
    val workDayHours: BigDecimal,
)
