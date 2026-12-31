package community.flock.eco.workday.application.assignment.domain.model

import java.time.LocalDate

/**
 * The work a person does for a client, optionally as part of a project and for the [job] it came from, from [from] up to
 * and including [to] (open-ended when null), for [hoursPerWeek] hours a week at [hourlyRate].
 */
data class Assignment(
    val internalId: Long,
    val code: String,
    val role: String?,
    val from: LocalDate,
    val to: LocalDate?,
    val hourlyRate: Double,
    val hoursPerWeek: Int,
    val client: AssignmentClient,
    val person: AssignmentPerson,
    val project: AssignmentProject?,
    val job: AssignmentJob? = null,
)
