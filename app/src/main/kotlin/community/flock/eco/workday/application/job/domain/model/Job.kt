package community.flock.eco.workday.application.job.domain.model

import java.time.Instant
import java.time.LocalDate

/**
 * A new assignment that is open: work a client asks for and nobody has been placed on yet.
 * It has a [title] and a [description]; when the work starts and ends ([startDate],
 * [endDate]), the [rate] it pays, the [client] that asks for it, the [reference] number the
 * client gives its request (such as SRQ177963) and the [deadline], the moment candidates
 * have to be offered by, are not always known up front, hence optional. So are the [cv] that
 * is offered for it and the [assignment] it led to, once somebody is placed on it.
 */
data class Job(
    val internalId: Long,
    val code: String,
    val title: String,
    val description: String,
    val startDate: LocalDate?,
    val endDate: LocalDate?,
    val rate: Double?,
    val client: JobClient? = null,
    val reference: String? = null,
    val deadline: Instant? = null,
    val assignment: JobAssignment? = null,
    val cv: JobCv? = null,
)
