package community.flock.eco.workday.application.event

import java.util.UUID

data class EventRatingForm(
    val personId: UUID,
    val eventCode: String,
    val rating: Int,
)
