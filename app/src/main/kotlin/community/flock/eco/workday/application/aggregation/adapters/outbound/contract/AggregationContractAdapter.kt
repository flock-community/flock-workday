package community.flock.eco.workday.application.aggregation.adapters.outbound.contract

import community.flock.eco.workday.application.aggregation.domain.model.Contract
import community.flock.eco.workday.application.aggregation.domain.model.ExternalContract
import community.flock.eco.workday.application.aggregation.domain.model.InternalContract
import community.flock.eco.workday.application.aggregation.domain.model.ManagementContract
import community.flock.eco.workday.application.aggregation.domain.model.Person
import community.flock.eco.workday.application.aggregation.domain.model.ServiceContract
import community.flock.eco.workday.application.aggregation.domain.ports.ContractPort
import community.flock.eco.workday.application.contract.domain.model.ContractPerson
import community.flock.eco.workday.application.contract.domain.services.ContractService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.contract.domain.model.Contract as ContractModel
import community.flock.eco.workday.application.contract.domain.model.ExternalContract as ExternalContractModel
import community.flock.eco.workday.application.contract.domain.model.InternalContract as InternalContractModel
import community.flock.eco.workday.application.contract.domain.model.ManagementContract as ManagementContractModel
import community.flock.eco.workday.application.contract.domain.model.ServiceContract as ServiceContractModel

// The aggregation slice takes the contracts from the domain service of the contract slice
@Component
class AggregationContractAdapter(
    private val contractService: ContractService,
) : ContractPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Contract> = contractService.findAllActive(from, to).map { it.toSource() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Contract> = contractService.findAllActiveByPerson(from, to, personUuid).map { it.toSource() }

    private fun ContractModel.toSource(): Contract =
        when (this) {
            is InternalContractModel ->
                InternalContract(
                    internalId,
                    code,
                    from,
                    to,
                    person.toSource(),
                    monthlySalary,
                    hoursPerWeek,
                    holidayHours,
                    hackTimeBudget,
                    billable,
                )
            is ExternalContractModel -> ExternalContract(internalId, code, from, to, person.toSource(), hourlyRate, hoursPerWeek, billable)
            is ManagementContractModel -> ManagementContract(internalId, code, from, to, person.toSource(), monthlyFee)
            is ServiceContractModel -> ServiceContract(internalId, code, from, to, monthlyCosts)
        }

    private fun ContractPerson.toSource() = Person(this.internalId, this.uuid, this.firstname, this.lastname, this.active)
}
