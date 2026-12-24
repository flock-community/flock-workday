package community.flock.eco.workday.application.unassignedday.domain.model

import java.util.UUID

/** Thrown when an unassigned days form refers to a person that does not exist. */
class UnassignedDayPersonNotFoundException(
    personId: UUID,
) : IllegalStateException("Cannot find person: $personId")
