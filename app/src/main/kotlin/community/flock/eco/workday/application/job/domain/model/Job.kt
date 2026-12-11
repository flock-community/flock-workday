package community.flock.eco.workday.application.job.domain.model

import java.time.LocalDate

/**
 * A new assignment that is open: work a client asks for and nobody has been placed on yet.
 * It has a [title] and a [description]; when the work starts and ends ([startDate],
 * [endDate]), the [rate] it pays and the [client] that asks for it are not always known up
 * front, hence optional.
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
)
