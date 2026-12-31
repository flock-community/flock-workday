package community.flock.eco.workday.application.aigentic.domain.model

import java.time.Instant
import java.time.LocalDate

/**
 * A job an agent read from an assignment email: the work a client asks for. What the email does
 * not say, such as the dates, the rate, which of the known clients asks for it or the reference
 * number of the request (such as SRQ177963 in the Stedin VMS) or the moment candidates have to be
 * offered by (the deadline, which many requests do not have), is null.
 */
data class EmailJob(
    val title: String,
    val description: String,
    val startDate: LocalDate?,
    val endDate: LocalDate?,
    val rateMin: Double?,
    val rateMax: Double?,
    val clientCode: String?,
    val reference: String? = null,
    val deadline: Instant? = null,
)
