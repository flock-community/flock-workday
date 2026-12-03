package community.flock.eco.workday.application.contract.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import java.time.LocalDate
import java.util.UUID

@Entity
@EntityListeners(EventEntityListeners::class)
class ContractExternal(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    personId: Long,
    from: LocalDate,
    to: LocalDate? = null,
    val hourlyRate: Double,
    val hoursPerWeek: Int,
    val billable: Boolean = true,
) : Contract(id, code, from, to, personId, ContractType.EXTERNAL)
