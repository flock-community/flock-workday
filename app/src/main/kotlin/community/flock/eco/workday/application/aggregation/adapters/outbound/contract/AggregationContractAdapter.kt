package community.flock.eco.workday.application.aggregation.adapters.outbound.contract

import community.flock.eco.workday.application.aggregation.domain.ports.ContractPort
import community.flock.eco.workday.application.contract.domain.model.Contract
import community.flock.eco.workday.application.contract.domain.services.ContractService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The aggregation slice takes the contracts from the domain service of the contract slice
@Component
class AggregationContractAdapter(
    private val contractService: ContractService,
) : ContractPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Contract> = contractService.findAllActive(from, to)

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Contract> = contractService.findAllActiveByPerson(from, to, personUuid)
}
