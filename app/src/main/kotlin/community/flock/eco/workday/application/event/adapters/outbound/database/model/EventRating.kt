package community.flock.eco.workday.application.event.adapters.outbound.database.model

import com.fasterxml.jackson.annotation.JsonIgnore
import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import jakarta.persistence.Id
import jakarta.persistence.IdClass
import jakarta.persistence.ManyToOne
import java.io.Serializable

@Entity
@EntityListeners(EventEntityListeners::class)
@IdClass(EventRatingId::class)
class EventRating(
    @Id
    @ManyToOne
    @JsonIgnore
    val event: Event,
    // The person lives in the person slice: the rating holds its internal id only.
    @Id
    @Column(name = "person_id")
    val personId: Long,
    val rating: Int,
)

data class EventRatingId(
    var event: Long? = null,
    var personId: Long? = null,
) : Serializable
