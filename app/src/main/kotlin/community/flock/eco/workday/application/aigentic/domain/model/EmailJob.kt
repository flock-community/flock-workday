package community.flock.eco.workday.application.aigentic.domain.model

import java.time.LocalDate

/**
 * A job an agent read from an assignment email: the work a client asks for. What the email does
 * not say, such as the dates, the rate or which of the known clients asks for it, is null.
 */
data class EmailJob(
    val title: String,
    val description: String,
    val startDate: LocalDate?,
    val endDate: LocalDate?,
    val rate: Double?,
    val clientCode: String?,
)
