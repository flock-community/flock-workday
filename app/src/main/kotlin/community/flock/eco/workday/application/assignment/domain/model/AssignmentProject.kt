package community.flock.eco.workday.application.assignment.domain.model

/** A project as the assignment slice knows it: what the work is part of. */
data class AssignmentProject(
    val internalId: Long,
    val code: String,
    val name: String,
)
