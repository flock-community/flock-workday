package community.flock.eco.workday.application.event.adapters.outbound.contract

import community.flock.eco.workday.application.contract.domain.model.Contract
import community.flock.eco.workday.application.contract.domain.model.InternalContract
import community.flock.eco.workday.application.contract.domain.services.ContractService
import community.flock.eco.workday.application.event.domain.model.HackTimeContract
import community.flock.eco.workday.application.event.domain.ports.ContractPort
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The event slice takes the contracts from the domain service of the contract slice
@Component
class EventContractAdapter(
    private val contractService: ContractService,
) : ContractPort {
    override fun findAllActiveInternal(
        from: LocalDate,
        to: LocalDate,
    ): List<HackTimeContract> = contractService.findAllActive(from, to).toHackTimeContracts()

    override fun findAllActiveInternalByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<HackTimeContract> = contractService.findAllActiveByPerson(from, to, personUuid).toHackTimeContracts()

    private fun List<Contract>.toHackTimeContracts(): List<HackTimeContract> =
        filterIsInstance<InternalContract>().map { HackTimeContract(it.person.uuid, it.from, it.to, it.hackTimeBudget) }
}
