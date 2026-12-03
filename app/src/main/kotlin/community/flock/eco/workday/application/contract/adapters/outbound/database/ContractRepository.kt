package community.flock.eco.workday.application.contract.adapters.outbound.database

import community.flock.eco.workday.application.contract.adapters.outbound.database.model.Contract
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.ContractType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.Optional

@Repository
interface ContractRepository : JpaRepository<Contract, Long> {
    fun findByCode(code: String): Optional<Contract>

    fun findAllByPersonId(
        personId: Long,
        page: Pageable,
    ): Page<Contract>

    fun deleteByCode(code: String)

    fun findAllByType(internal: ContractType): Iterable<Contract>

    fun findAllByToBetween(
        start: LocalDate?,
        end: LocalDate?,
    ): Iterable<Contract>

    fun findAllByToAfterOrToNull(
        to: LocalDate?,
        page: Pageable,
    ): Page<Contract>

    @Query("SELECT c FROM Contract c WHERE c.from <= :to AND (c.to is null OR c.to >= :from)")
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Contract>

    @Query("SELECT c FROM Contract c WHERE c.from <= :to AND (c.to is null OR c.to >= :from) AND c.personId = :personId")
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personId: Long,
    ): List<Contract>
}
