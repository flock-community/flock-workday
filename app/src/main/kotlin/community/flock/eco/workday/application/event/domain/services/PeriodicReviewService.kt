package community.flock.eco.workday.application.event.domain.services

import community.flock.eco.workday.application.event.domain.model.EventPersonName
import community.flock.eco.workday.application.event.domain.model.EventType
import community.flock.eco.workday.application.event.domain.model.PeriodicReviewDue
import community.flock.eco.workday.application.event.domain.ports.ContractPort
import community.flock.eco.workday.application.event.domain.ports.EventPersistencePort
import community.flock.eco.workday.application.event.domain.ports.PersonPort
import java.time.LocalDate

class PeriodicReviewService(
    private val personPort: PersonPort,
    private val contractPort: ContractPort,
    private val eventRepository: EventPersistencePort,
) {
    /**
     * Active persons with a periodic review whose next one is due on or before [before]: six months
     * after their last review (a planned one in the future counts). Persons without any review are left out.
     */
    fun findAllDue(before: LocalDate): List<PeriodicReviewDue> =
        withLastReview(personPort.findAllActiveNames())
            .filter { it.dueDate != null && !it.dueDate.isAfter(before) }
            .sortedBy { it.dueDate }

    /**
     * Every active person with an internal contract running on [on], with their last review and when
     * the next one is due. Persons who never had a review come first, then the longest ago.
     */
    fun findAllInternal(on: LocalDate): List<PeriodicReviewDue> {
        val internal = contractPort.findAllActiveInternal(on, on).map { it.personUuid }.toSet()
        return withLastReview(personPort.findAllActiveNames().filter { it.uuid in internal })
            .sortedWith(compareBy({ it.lastReview }, { it.person.firstname }, { it.person.lastname }))
    }

    private fun withLastReview(persons: List<EventPersonName>): List<PeriodicReviewDue> {
        val lastReviews = eventRepository.findLastDatePerPersonByEventType(EventType.PERIODIC_REVIEW)

        return persons.map { person ->
            val lastReview = lastReviews[person.internalId]
            PeriodicReviewDue(person, lastReview, lastReview?.plusMonths(INTERVAL_MONTHS))
        }
    }

    companion object {
        const val INTERVAL_MONTHS = 6L
    }
}
