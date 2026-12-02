package community.flock.eco.workday.application.event.adapters.outbound.database

import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventRating
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventRatingId
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface EventRatingRepository : JpaRepository<EventRating, EventRatingId> {
    fun findByEventCode(eventCode: String): Iterable<EventRating>

    fun deleteByEventCode(code: String)

    fun deleteByEventCodeAndPersonUuid(
        eventCode: String,
        personUuid: UUID,
    )
}
