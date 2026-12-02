package community.flock.eco.workday.application.event.domain.model

import community.flock.eco.workday.application.person.domain.model.PersonName
import java.time.LocalDate
import java.util.UUID

data class PeriodicReviewDue(
    val person: PersonName,
    // Null when the person never had a review, and then nothing is due yet either.
    val lastReview: LocalDate?,
    val dueDate: LocalDate?,
) {
    val personUuid: UUID get() = person.uuid

    val personName: String get() = "${person.firstname} ${person.lastname}"
}
