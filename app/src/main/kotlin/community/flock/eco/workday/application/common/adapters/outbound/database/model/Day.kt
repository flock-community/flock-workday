package community.flock.eco.workday.application.common.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import jakarta.persistence.FetchType
import jakarta.persistence.Inheritance
import jakarta.persistence.InheritanceType
import java.time.LocalDate
import java.util.UUID

@Entity
@Inheritance(
    strategy = InheritanceType.JOINED,
)
@EntityListeners(EventEntityListeners::class)
abstract class Day(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    open val from: LocalDate = LocalDate.now(),
    open val to: LocalDate = LocalDate.now(),
    open var hours: Double,
    @ElementCollection(fetch = FetchType.EAGER)
    open val days: MutableList<Double>? = null,
) : AbstractCodeEntity(id, code)
