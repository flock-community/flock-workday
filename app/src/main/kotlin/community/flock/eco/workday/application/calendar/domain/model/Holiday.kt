package community.flock.eco.workday.application.calendar.domain.model

import java.time.LocalDate

/** A holiday of the person called [personName], from [from] up to and including [to]. */
data class Holiday(
    val code: String,
    val from: LocalDate,
    val to: LocalDate,
    val personName: String,
)
