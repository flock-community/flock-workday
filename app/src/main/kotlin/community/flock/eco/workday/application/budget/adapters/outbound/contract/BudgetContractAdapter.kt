package community.flock.eco.workday.application.budget.adapters.outbound.contract

import community.flock.eco.workday.application.budget.domain.ports.ContractPort
import community.flock.eco.workday.application.contract.domain.model.Contract
import community.flock.eco.workday.application.contract.domain.services.ContractService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The budget slice takes the contracts from the domain service of the contract slice
@Component
class BudgetContractAdapter(
    private val contractService: ContractService,
) : ContractPort {
    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Contract> = contractService.findAllActiveByPerson(from, to, personUuid)
}
