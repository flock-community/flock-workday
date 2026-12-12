package community.flock.eco.workday.application.aigentic.domain.model

import java.time.LocalDate

/**
 * A job an agent read from an assignment email: the work a client asks for. What the email does
 * not say, such as the dates, the rate, which of the known clients asks for it or the reference
 * number of the request (such as SRQ177963 in the Stedin VMS) or the deadline to offer candidates, is null.
 */
data class EmailJob(
    val title: String,
    val description: String,
    val startDate: LocalDate?,
    val endDate: LocalDate?,
    val rate: Double?,
    val clientCode: String?,
    val reference: String? = null,
    val deadline: LocalDate? = null,
)
