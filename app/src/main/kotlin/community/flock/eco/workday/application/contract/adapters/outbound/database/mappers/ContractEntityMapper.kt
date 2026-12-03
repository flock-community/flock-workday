package community.flock.eco.workday.application.contract.adapters.outbound.database.mappers

import community.flock.eco.workday.application.contract.adapters.outbound.person.toContractPerson
import community.flock.eco.workday.application.contract.domain.model.Contract
import community.flock.eco.workday.application.contract.domain.model.ExternalContract
import community.flock.eco.workday.application.contract.domain.model.InternalContract
import community.flock.eco.workday.application.contract.domain.model.ManagementContract
import community.flock.eco.workday.application.contract.domain.model.ServiceContract
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.Contract as ContractEntity
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.ContractExternal as ContractExternalEntity
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.ContractInternal as ContractInternalEntity
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.ContractManagement as ContractManagementEntity
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.ContractService as ContractServiceEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity

fun ContractEntity.toDomain(): Contract =
    when (this) {
        is ContractInternalEntity -> toDomain()
        is ContractExternalEntity -> toDomain()
        is ContractManagementEntity -> toDomain()
        is ContractServiceEntity -> toDomain()
        else -> error("Unknown kind of contract: ${this::class.simpleName}")
    }

fun ContractInternalEntity.toDomain(): InternalContract =
    mapper {
        internalId = it.id
        person = it.personEntity().toDomain().toContractPerson()
    }

fun ContractExternalEntity.toDomain(): ExternalContract =
    mapper {
        internalId = it.id
        person = it.personEntity().toDomain().toContractPerson()
    }

fun ContractManagementEntity.toDomain(): ManagementContract =
    mapper {
        internalId = it.id
        person = it.personEntity().toDomain().toContractPerson()
    }

fun ContractServiceEntity.toDomain(): ServiceContract =
    mapper {
        internalId = it.id
    }

/** The entity to save for [this] contract; [person] is the entity of the person it is with. */
fun InternalContract.toEntity(person: PersonEntity): ContractInternalEntity =
    mapper {
        id = it.internalId
        this.person = person
    }

fun ExternalContract.toEntity(person: PersonEntity): ContractExternalEntity =
    mapper {
        id = it.internalId
        this.person = person
    }

fun ManagementContract.toEntity(person: PersonEntity): ContractManagementEntity =
    mapper {
        id = it.internalId
        this.person = person
    }

fun ServiceContract.toEntity(): ContractServiceEntity =
    mapper {
        id = it.internalId
    }

// Only a service contract is without a person, and that is not one of the kinds this is used for
private fun ContractEntity.personEntity(): PersonEntity = person ?: error("Contract $code has no person")
