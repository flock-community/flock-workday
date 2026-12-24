package community.flock.eco.workday.application.person.domain.model

import community.flock.eco.workday.application.common.domain.model.Event

/**
 * [person] is about to be deleted. It is published within the unit of work, while the person is
 * still there, so that a slice whose data goes along with the person can delete it itself.
 */
data class DeletePersonEvent(
    val person: Person,
) : Event
