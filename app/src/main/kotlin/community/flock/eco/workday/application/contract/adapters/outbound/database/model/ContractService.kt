package community.flock.eco.workday.application.contract.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import java.time.LocalDate
import java.util.UUID

@Entity
@EntityListeners(EventEntityListeners::class)
class ContractService(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    from: LocalDate,
    to: LocalDate? = null,
    val monthlyCosts: Double,
    val description: String,
) : Contract(id, code, from, to, null, ContractType.SERVICE)
