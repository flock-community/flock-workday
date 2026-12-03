package community.flock.eco.workday.application.assignment.domain.model

/** A client as the assignment slice knows it: who the work is for. */
data class AssignmentClient(
    val internalId: Long,
    val code: String,
    val name: String,
)
