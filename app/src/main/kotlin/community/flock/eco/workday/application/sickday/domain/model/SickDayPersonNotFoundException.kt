package community.flock.eco.workday.application.sickday.domain.model

import java.util.UUID

/**
 * Thrown when a sick day form refers to a person that does not exist. An illegal state
 * exception, as it was before sick days had a domain of their own, so that it keeps ending up
 * as the same error response.
 */
class SickDayPersonNotFoundException(
    personId: UUID,
) : IllegalStateException("Cannot find person: $personId")
