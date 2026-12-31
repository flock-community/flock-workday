package community.flock.eco.workday.application.job.domain.model

import java.time.Instant
import java.time.LocalDate

/**
 * A new assignment that is open: work a client asks for and nobody has been placed on yet.
 * It has a [title] and a [description]; when the work starts and ends ([startDate],
 * [endDate]), the lowest and highest rate it pays ([rateMin] and [rateMax], the same for a
 * fixed rate), the [client] that asks for it, the [reference] number the client gives its
 * request (such as SRQ177963) and the [deadline], the moment candidates have to be offered
 * by, are not always known up front, hence optional. [createdAt] is the moment the job was
 * added; it is not known for jobs from before it was kept.
 */
data class Job(
    val internalId: Long,
    val code: String,
    val title: String,
    val description: String,
    val startDate: LocalDate?,
    val endDate: LocalDate?,
    val rateMin: Double?,
    val rateMax: Double?,
    val client: JobClient? = null,
    val reference: String? = null,
    val deadline: Instant? = null,
    val createdAt: Instant? = null,
)
