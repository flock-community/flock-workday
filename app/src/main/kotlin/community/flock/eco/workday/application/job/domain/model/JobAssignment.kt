package community.flock.eco.workday.application.job.domain.model

import java.time.LocalDate

/**
 * An assignment as the job slice knows it: the work a job led to, done by the person called
 * [personName] for the client called [clientName]. What it pays is left out.
 */
data class JobAssignment(
    val internalId: Long,
    val code: String,
    val role: String?,
    val from: LocalDate,
    val to: LocalDate?,
    val clientName: String,
    val personName: String,
)
