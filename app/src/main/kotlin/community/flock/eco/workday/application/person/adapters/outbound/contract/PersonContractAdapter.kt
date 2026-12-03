package community.flock.eco.workday.application.person.adapters.outbound.contract

import community.flock.eco.workday.application.contract.domain.model.Contract
import community.flock.eco.workday.application.contract.domain.model.ContractPerson
import community.flock.eco.workday.application.contract.domain.model.ExternalContract
import community.flock.eco.workday.application.contract.domain.model.InternalContract
import community.flock.eco.workday.application.contract.domain.model.ManagementContract
import community.flock.eco.workday.application.contract.domain.model.ServiceContract
import community.flock.eco.workday.application.contract.domain.services.ContractService
import community.flock.eco.workday.application.person.domain.model.ReportContract
import community.flock.eco.workday.application.person.domain.model.ReportExternalContract
import community.flock.eco.workday.application.person.domain.model.ReportInternalContract
import community.flock.eco.workday.application.person.domain.model.ReportManagementContract
import community.flock.eco.workday.application.person.domain.model.ReportPerson
import community.flock.eco.workday.application.person.domain.model.ReportServiceContract
import community.flock.eco.workday.application.person.domain.ports.ContractPort
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The person slice takes the contracts from the domain service of the contract slice
@Component
class PersonContractAdapter(
    private val contractService: ContractService,
) : ContractPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<ReportContract> = contractService.findAllActive(from, to).map { it.toReportContract() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<ReportContract> = contractService.findAllActiveByPerson(from, to, personUuid).map { it.toReportContract() }

    private fun Contract.toReportContract(): ReportContract =
        when (this) {
            is InternalContract -> ReportInternalContract(person?.toReportPerson(), from, to, hoursPerWeek, monthlySalary)
            is ExternalContract -> ReportExternalContract(person?.toReportPerson(), from, to, hoursPerWeek, hourlyRate)
            is ManagementContract -> ReportManagementContract(person?.toReportPerson(), from, to, monthlyFee)
            is ServiceContract -> ReportServiceContract(person?.toReportPerson(), from, to)
        }

    private fun ContractPerson.toReportPerson() = ReportPerson(uuid, firstname, lastname, active)
}
