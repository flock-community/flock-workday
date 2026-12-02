package community.flock.eco.workday.application.contract.service

import community.flock.eco.workday.application.contract.adapters.outbound.database.ContractRepository
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.Contract
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

/**
 * Looks up the JPA entities of contracts, for slices that work on entities and do not have an
 * isolated domain yet. Slices with an isolated domain use the domain ContractService.
 */
@Component
class ContractEntityFinder(
    private val contractRepository: ContractRepository,
) {
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Contract> = contractRepository.findAllActive(from, to)

    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personCode: UUID,
    ): List<Contract> = contractRepository.findAllActiveByPerson(from, to, personCode)
}
