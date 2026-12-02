package community.flock.eco.workday.application.contract.adapters.outbound.database.model

import community.flock.eco.workday.application.common.model.AbstractCodeEntity
import community.flock.eco.workday.application.common.model.Period
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Inheritance
import jakarta.persistence.InheritanceType
import jakarta.persistence.ManyToOne
import java.time.LocalDate
import java.util.UUID

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
abstract class Contract(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    override val from: LocalDate,
    override val to: LocalDate?,
    @ManyToOne(fetch = FetchType.EAGER)
    open val person: Person?,
    @Enumerated(EnumType.STRING)
    open val type: ContractType,
) : AbstractCodeEntity(id, code),
    Period
