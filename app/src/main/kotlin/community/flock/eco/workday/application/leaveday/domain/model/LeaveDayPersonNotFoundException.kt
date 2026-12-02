package community.flock.eco.workday.application.leaveday.domain.model

import java.util.UUID

/**
 * Thrown when a leave day form refers to a person that does not exist. An illegal state
 * exception, as it was before leave days had a domain of their own, so that it keeps ending up
 * as the same error response.
 */
class LeaveDayPersonNotFoundException(
    personId: UUID,
) : IllegalStateException("Cannot find person: $personId")
