package community.flock.eco.workday.application.contract.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.contract.domain.model.Contract
import community.flock.eco.workday.application.contract.domain.model.ContractPerson
import community.flock.eco.workday.application.contract.domain.model.ContractPersonNotFoundException
import community.flock.eco.workday.application.contract.domain.model.ExternalContract
import community.flock.eco.workday.application.contract.domain.model.ExternalContractForm
import community.flock.eco.workday.application.contract.domain.model.InternalContract
import community.flock.eco.workday.application.contract.domain.model.InternalContractForm
import community.flock.eco.workday.application.contract.domain.model.ManagementContract
import community.flock.eco.workday.application.contract.domain.model.ManagementContractForm
import community.flock.eco.workday.application.contract.domain.model.ServiceContract
import community.flock.eco.workday.application.contract.domain.model.ServiceContractForm
import community.flock.eco.workday.application.contract.domain.ports.ContractPersistencePort
import community.flock.eco.workday.application.contract.domain.ports.PersonPort
import java.time.LocalDate
import java.util.UUID

/**
 * Contracts of the four kinds. An update only applies to a contract of the kind of the form:
 * for a contract of another kind, or an unknown code, it returns null. A contract stays with
 * its person: the person of the form only counts for a new contract. It keeps its code as well,
 * for as long as it exists.
 */
class ContractService(
    private val contractRepository: ContractPersistencePort,
    private val personPort: PersonPort,
) {
    fun findAll(pageable: Pageable): Page<Contract> = contractRepository.findAll(pageable)

    fun findByCode(code: String): Contract? = contractRepository.findByCode(code)

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<Contract> = contractRepository.findAllByPersonUuid(personUuid, pageable)

    fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<Contract> = contractRepository.findAllByPersonUserCode(userCode, pageable)

    fun findAllByToBetween(
        start: LocalDate?,
        end: LocalDate?,
    ): List<Contract> = contractRepository.findAllByToBetween(start, end)

    fun findAllByToAfterOrToNull(
        to: LocalDate,
        pageable: Pageable,
    ): Page<Contract> = contractRepository.findAllByToAfterOrToNull(to, pageable)

    fun create(form: ExternalContractForm): ExternalContract = contractRepository.save(form.internalize())

    fun create(form: InternalContractForm): InternalContract = contractRepository.save(form.internalize())

    fun create(form: ManagementContractForm): ManagementContract = contractRepository.save(form.internalize())

    fun create(form: ServiceContractForm): ServiceContract = contractRepository.save(form.internalize())

    fun update(
        code: String,
        form: ExternalContractForm,
    ): ExternalContract? =
        (findByCode(code) as? ExternalContract)
            ?.let { contractRepository.save(form.internalize(it)) }

    fun update(
        code: String,
        form: InternalContractForm,
    ): InternalContract? =
        (findByCode(code) as? InternalContract)
            ?.let { contractRepository.save(form.internalize(it)) }

    fun update(
        code: String,
        form: ManagementContractForm,
    ): ManagementContract? =
        (findByCode(code) as? ManagementContract)
            ?.let { contractRepository.save(form.internalize(it)) }

    fun update(
        code: String,
        form: ServiceContractForm,
    ): ServiceContract? =
        (findByCode(code) as? ServiceContract)
            ?.let { contractRepository.save(form.internalize(it)) }

    fun deleteByCode(code: String) = contractRepository.deleteByCode(code)

    private fun ExternalContractForm.internalize(existing: ExternalContract? = null) =
        ExternalContract(
            internalId = existing?.internalId ?: 0,
            code = existing?.code ?: newCode(),
            from = from,
            to = to,
            person = existing?.person ?: findPerson(personId),
            hourlyRate = hourlyRate,
            hoursPerWeek = hoursPerWeek,
            billable = billable,
        )

    private fun InternalContractForm.internalize(existing: InternalContract? = null) =
        InternalContract(
            internalId = existing?.internalId ?: 0,
            code = existing?.code ?: newCode(),
            from = from,
            to = to,
            person = existing?.person ?: findPerson(personId),
            monthlySalary = monthlySalary,
            hoursPerWeek = hoursPerWeek,
            holidayHours = holidayHours,
            hackTimeBudget = hackTimeBudget,
            billable = billable,
            trainingTimeBudget = trainingTimeBudget,
            trainingMoneyBudget = trainingMoneyBudget,
        )

    private fun ManagementContractForm.internalize(existing: ManagementContract? = null) =
        ManagementContract(
            internalId = existing?.internalId ?: 0,
            code = existing?.code ?: newCode(),
            from = from,
            to = to,
            person = existing?.person ?: findPerson(personId),
            monthlyFee = monthlyFee,
        )

    private fun ServiceContractForm.internalize(existing: ServiceContract? = null) =
        ServiceContract(
            internalId = existing?.internalId ?: 0,
            code = existing?.code ?: newCode(),
            from = from,
            to = to,
            monthlyCosts = monthlyCosts,
            description = description,
        )

    private fun findPerson(personId: UUID): ContractPerson = personPort.findByUuid(personId) ?: throw ContractPersonNotFoundException()

    private fun newCode(): String = UUID.randomUUID().toString()

    /** The contracts that have at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Contract> = contractRepository.findAllActive(from, to)

    /** The contracts of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Contract> = contractRepository.findAllActiveByPerson(from, to, personUuid)
}
