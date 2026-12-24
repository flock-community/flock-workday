package community.flock.eco.workday.application.unassignedhours.domain.model

import java.util.UUID

/** Thrown when an unassigned hours form refers to a person that does not exist. */
class UnassignedHoursPersonNotFoundException(
    personId: UUID,
) : IllegalStateException("Cannot find person: $personId")
