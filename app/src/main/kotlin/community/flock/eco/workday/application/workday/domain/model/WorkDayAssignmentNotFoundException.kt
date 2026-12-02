package community.flock.eco.workday.application.workday.domain.model

/**
 * Thrown when a work day form refers to an assignment that does not exist. An illegal state
 * exception, as it was before work days had a domain of their own, so that it keeps ending up
 * as the same error response.
 */
class WorkDayAssignmentNotFoundException(
    assignmentCode: String,
) : IllegalStateException("Cannot find assignment: $assignmentCode")
