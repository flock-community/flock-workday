package community.flock.eco.workday.application.contract.adapters.outbound.database.mappers

import community.flock.eco.workday.application.contract.domain.model.Contract
import community.flock.eco.workday.application.contract.domain.model.ContractPerson
import community.flock.eco.workday.application.contract.domain.model.ExternalContract
import community.flock.eco.workday.application.contract.domain.model.InternalContract
import community.flock.eco.workday.application.contract.domain.model.ManagementContract
import community.flock.eco.workday.application.contract.domain.model.ServiceContract
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.Contract as ContractEntity
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.ContractExternal as ContractExternalEntity
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.ContractInternal as ContractInternalEntity
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.ContractManagement as ContractManagementEntity
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.ContractService as ContractServiceEntity

/** The domain contract of [this] entity; [person] is the person its person id refers to, none for a service contract. */
fun ContractEntity.toDomain(person: ContractPerson?): Contract =
    when (this) {
        is ContractInternalEntity -> toDomain(person.required(this))
        is ContractExternalEntity -> toDomain(person.required(this))
        is ContractManagementEntity -> toDomain(person.required(this))
        is ContractServiceEntity -> toDomain()
        else -> error("Unknown kind of contract: ${this::class.simpleName}")
    }

fun ContractInternalEntity.toDomain(person: ContractPerson): InternalContract =
    mapper {
        internalId = it.id
        this.person = person
    }

fun ContractExternalEntity.toDomain(person: ContractPerson): ExternalContract =
    mapper {
        internalId = it.id
        this.person = person
    }

fun ContractManagementEntity.toDomain(person: ContractPerson): ManagementContract =
    mapper {
        internalId = it.id
        this.person = person
    }

fun ContractServiceEntity.toDomain(): ServiceContract =
    mapper {
        internalId = it.id
    }

fun InternalContract.toEntity(): ContractInternalEntity =
    mapper {
        id = it.internalId
        personId = it.person.internalId
    }

fun ExternalContract.toEntity(): ContractExternalEntity =
    mapper {
        id = it.internalId
        personId = it.person.internalId
    }

fun ManagementContract.toEntity(): ContractManagementEntity =
    mapper {
        id = it.internalId
        personId = it.person.internalId
    }

fun ServiceContract.toEntity(): ContractServiceEntity =
    mapper {
        id = it.internalId
    }

// Only a service contract is without a person, and that is not one of the kinds this is used for
private fun ContractPerson?.required(contract: ContractEntity): ContractPerson = this ?: error("Contract ${contract.code} has no person")
