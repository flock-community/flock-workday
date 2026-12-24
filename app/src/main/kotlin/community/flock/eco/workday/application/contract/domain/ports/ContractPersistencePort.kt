package community.flock.eco.workday.application.contract.domain.ports

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.contract.domain.model.Contract
import community.flock.eco.workday.application.contract.domain.model.ExternalContract
import community.flock.eco.workday.application.contract.domain.model.InternalContract
import community.flock.eco.workday.application.contract.domain.model.ManagementContract
import community.flock.eco.workday.application.contract.domain.model.ServiceContract
import java.time.LocalDate
import java.util.UUID

interface ContractPersistencePort {
    fun findAll(pageable: Pageable): Page<Contract>

    fun findByCode(code: String): Contract?

    /** As [findByCode], locked until the end of the unit of work: what the audit trail compares a change with. */
    fun findByCodeForUpdate(code: String): Contract?

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<Contract>

    /** The contracts of the person behind the user with [userCode]. */
    fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<Contract>

    /** The contracts that end between [start] and [end], both included. */
    fun findAllByToBetween(
        start: LocalDate?,
        end: LocalDate?,
    ): List<Contract>

    /** The contracts that end after [to] or do not end at all. */
    fun findAllByToAfterOrToNull(
        to: LocalDate,
        pageable: Pageable,
    ): Page<Contract>

    /** The contracts that run on at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Contract>

    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Contract>

    /** Saves [contract]; a new one has internal id 0. */
    fun save(contract: InternalContract): InternalContract

    fun save(contract: ExternalContract): ExternalContract

    fun save(contract: ManagementContract): ManagementContract

    fun save(contract: ServiceContract): ServiceContract

    fun deleteByCode(code: String)
}
