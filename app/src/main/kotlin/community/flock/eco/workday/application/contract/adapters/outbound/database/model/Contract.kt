package community.flock.eco.workday.application.contract.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.model.AbstractCodeEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Inheritance
import jakarta.persistence.InheritanceType
import java.time.LocalDate
import java.util.UUID

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
abstract class Contract(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    open val from: LocalDate,
    open val to: LocalDate?,
    // The person lives in the person slice: the contract holds its internal id only.
    @Column(name = "person_id")
    open val personId: Long?,
    @Enumerated(EnumType.STRING)
    open val type: ContractType,
) : AbstractCodeEntity(id, code)
