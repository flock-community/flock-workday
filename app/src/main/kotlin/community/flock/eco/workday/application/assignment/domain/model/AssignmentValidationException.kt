package community.flock.eco.workday.application.assignment.domain.model

/**
 * Thrown when an assignment form refers to something that does not exist. These are illegal
 * state exceptions, as they were before the assignment had a domain of its own, so that
 * they keep ending up as the same error response.
 */
sealed class AssignmentValidationException(
    override val message: String,
) : IllegalStateException(message)

class AssignmentClientNotFoundException : AssignmentValidationException("Cannot find Client")

class AssignmentJobNotFoundException : AssignmentValidationException("Cannot find Job")

class AssignmentPersonNotFoundException : AssignmentValidationException("Cannot find Person")
