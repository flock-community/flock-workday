package community.flock.eco.workday.application.contract.adapters.inbound.mappers

import community.flock.eco.workday.application.contract.domain.model.Contract
import community.flock.eco.workday.application.contract.domain.model.ContractPerson
import community.flock.eco.workday.application.contract.domain.model.ContractType
import community.flock.eco.workday.application.contract.domain.model.ExternalContract
import community.flock.eco.workday.application.contract.domain.model.ExternalContractForm
import community.flock.eco.workday.application.contract.domain.model.InternalContract
import community.flock.eco.workday.application.contract.domain.model.InternalContractForm
import community.flock.eco.workday.application.contract.domain.model.ManagementContract
import community.flock.eco.workday.application.contract.domain.model.ManagementContractForm
import community.flock.eco.workday.application.contract.domain.model.ServiceContract
import community.flock.eco.workday.application.contract.domain.model.ServiceContractForm
import community.flock.kmapper.mapper
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.api.model.Contract as ContractApi
import community.flock.eco.workday.api.model.ContractExternal as ContractExternalApi
import community.flock.eco.workday.api.model.ContractExternalForm as ContractExternalFormApi
import community.flock.eco.workday.api.model.ContractInternal as ContractInternalApi
import community.flock.eco.workday.api.model.ContractInternalForm as ContractInternalFormApi
import community.flock.eco.workday.api.model.ContractManagement as ContractManagementApi
import community.flock.eco.workday.api.model.ContractManagementForm as ContractManagementFormApi
import community.flock.eco.workday.api.model.ContractService as ContractServiceApi
import community.flock.eco.workday.api.model.ContractServiceForm as ContractServiceFormApi
import community.flock.eco.workday.api.model.ContractType as ContractTypeApi
import community.flock.eco.workday.api.model.Person as PersonApi

/** A contract of any kind, with the fields its kind does not have left empty. */
fun Contract.produceContract(): ContractApi =
    ContractApi(
        id = internalId,
        code = code,
        from = from.toString(),
        to = to?.toString(),
        person = person?.produceContractPerson(),
        type = type.produce(),
        monthlySalary = (this as? InternalContract)?.monthlySalary,
        hoursPerWeek =
            when (this) {
                is InternalContract -> hoursPerWeek
                is ExternalContract -> hoursPerWeek
                else -> null
            },
        holidayHours = (this as? InternalContract)?.holidayHours,
        hackTimeBudget = (this as? InternalContract)?.hackTimeBudget,
        hourlyRate = (this as? ExternalContract)?.hourlyRate,
        monthlyFee = (this as? ManagementContract)?.monthlyFee,
        monthlyCosts = (this as? ServiceContract)?.monthlyCosts,
        description = (this as? ServiceContract)?.description,
        billable =
            when (this) {
                is InternalContract -> billable
                is ExternalContract -> billable
                else -> null
            },
        trainingTimeBudget = (this as? InternalContract)?.trainingTimeBudget,
        trainingMoneyBudget = (this as? InternalContract)?.trainingMoneyBudget?.toDouble(),
    )

fun InternalContract.produce(): ContractInternalApi =
    mapper {
        id = it.internalId
        from = it.from.toString()
        to = it.to?.toString()
        person = it.person.produceContractPerson()
        type = it.type.produce()
        trainingMoneyBudget = it.trainingMoneyBudget.toDouble()
    }

fun ExternalContract.produce(): ContractExternalApi =
    mapper {
        id = it.internalId
        from = it.from.toString()
        to = it.to?.toString()
        person = it.person.produceContractPerson()
        type = it.type.produce()
    }

fun ManagementContract.produce(): ContractManagementApi =
    mapper {
        id = it.internalId
        from = it.from.toString()
        to = it.to?.toString()
        person = it.person.produceContractPerson()
        type = it.type.produce()
    }

fun ServiceContract.produce(): ContractServiceApi =
    mapper {
        id = it.internalId
        from = it.from.toString()
        to = it.to?.toString()
        person = null
        type = it.type.produce()
    }

private fun ContractType.produce(): ContractTypeApi =
    when (this) {
        ContractType.INTERNAL -> ContractTypeApi.INTERNAL
        ContractType.EXTERNAL -> ContractTypeApi.EXTERNAL
        ContractType.MANAGEMENT -> ContractTypeApi.MANAGEMENT
        ContractType.SERVICE -> ContractTypeApi.SERVICE
    }

/** The person of a contract, without address, user and photo. */
private fun ContractPerson.produceContractPerson(): PersonApi =
    mapper {
        id = it.internalId
        uuid = it.uuid.toString()
        birthdate = it.birthdate?.toString()
        joinDate = it.joinDate?.toString()
        lastActiveAt = it.lastActiveAt?.toString()
        address = null
        user = null
        fullName = it.getFullName()
        photo = null
    }

fun ContractInternalFormApi.consume(): InternalContractForm =
    mapper {
        personId = it.personId?.let(UUID::fromString) ?: error("personId is required")
        monthlySalary = it.monthlySalary ?: 0.0
        hoursPerWeek = it.hoursPerWeek ?: 0
        from = it.from?.let(LocalDate::parse) ?: error("from is required")
        to = it.to?.let(LocalDate::parse)
        holidayHours = it.holidayHours ?: 0
        hackTimeBudget = it.hackTimeBudget ?: 0
        billable = it.billable ?: true
        trainingTimeBudget = it.trainingTimeBudget ?: 0
        trainingMoneyBudget = it.trainingMoneyBudget?.toBigDecimal() ?: BigDecimal.ZERO
    }

fun ContractExternalFormApi.consume(): ExternalContractForm =
    mapper {
        personId = it.personId?.let(UUID::fromString) ?: error("personId is required")
        hourlyRate = it.hourlyRate ?: 0.0
        hoursPerWeek = it.hoursPerWeek ?: 0
        from = it.from?.let(LocalDate::parse) ?: error("from is required")
        to = it.to?.let(LocalDate::parse)
        billable = it.billable ?: true
    }

fun ContractManagementFormApi.consume(): ManagementContractForm =
    mapper {
        personId = it.personId?.let(UUID::fromString) ?: error("personId is required")
        monthlyFee = it.monthlyFee ?: 0.0
        from = it.from?.let(LocalDate::parse) ?: error("from is required")
        to = it.to?.let(LocalDate::parse)
    }

fun ContractServiceFormApi.consume(): ServiceContractForm =
    mapper {
        monthlyCosts = it.monthlyCosts ?: 0.0
        description = it.description ?: ""
        from = it.from?.let(LocalDate::parse) ?: error("from is required")
        to = it.to?.let(LocalDate::parse)
    }
