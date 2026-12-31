package community.flock.eco.workday.application.assignment.domain.model

/** A job as the assignment slice knows it: the request the work came from. */
data class AssignmentJob(
    val internalId: Long,
    val code: String,
    val title: String,
)
