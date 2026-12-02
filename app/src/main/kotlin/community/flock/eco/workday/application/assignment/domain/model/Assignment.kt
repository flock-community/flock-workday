package community.flock.eco.workday.application.assignment.domain.model

import community.flock.eco.workday.application.client.domain.model.Client
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.project.domain.model.Project
import java.time.LocalDate

/**
 * The work a person does for a client, optionally as part of a project, from [from] up to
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
    val client: Client,
    val person: Person,
    val project: Project?,
)
