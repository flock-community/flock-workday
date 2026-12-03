package community.flock.eco.workday.application.contract.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.contract.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.contract.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.contract.domain.model.Contract
import community.flock.eco.workday.application.contract.domain.model.ContractPerson
import community.flock.eco.workday.application.contract.domain.model.ExternalContract
import community.flock.eco.workday.application.contract.domain.model.InternalContract
import community.flock.eco.workday.application.contract.domain.model.ManagementContract
import community.flock.eco.workday.application.contract.domain.model.ServiceContract
import community.flock.eco.workday.application.contract.domain.ports.ContractPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity

@Component
@Transactional
class ContractPersistenceAdapter(
    private val contractRepository: ContractRepository,
    private val entityManager: EntityManager,
) : ContractPersistencePort {
    override fun findAll(pageable: Pageable): Page<Contract> =
        contractRepository
            .findAll(pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findByCode(code: String): Contract? =
        contractRepository
            .findByCode(code)
            .toNullable()
            ?.toDomain()

    override fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<Contract> =
        contractRepository
            .findAllByPersonUuid(personUuid, pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<Contract> =
        contractRepository
            .findAllByPersonUserCode(userCode, pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllByToBetween(
        start: LocalDate?,
        end: LocalDate?,
    ): List<Contract> =
        contractRepository
            .findAllByToBetween(start, end)
            .map { it.toDomain() }

    override fun findAllByToAfterOrToNull(
        to: LocalDate,
        pageable: Pageable,
    ): Page<Contract> =
        contractRepository
            .findAllByToAfterOrToNull(to, pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Contract> =
        contractRepository
            .findAllActive(from, to)
            .map { it.toDomain() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Contract> =
        contractRepository
            .findAllActiveByPerson(from, to, personUuid)
            .map { it.toDomain() }

    override fun save(contract: InternalContract): InternalContract =
        contractRepository
            .save(contract.toEntity(contract.person.reference()))
            .toDomain()

    override fun save(contract: ExternalContract): ExternalContract =
        contractRepository
            .save(contract.toEntity(contract.person.reference()))
            .toDomain()

    override fun save(contract: ManagementContract): ManagementContract =
        contractRepository
            .save(contract.toEntity(contract.person.reference()))
            .toDomain()

    override fun save(contract: ServiceContract): ServiceContract =
        contractRepository
            .save(contract.toEntity())
            .toDomain()

    override fun deleteByCode(code: String) = contractRepository.deleteByCode(code)

    private fun ContractPerson.reference(): PersonEntity = entityManager.getReference(PersonEntity::class.java, internalId)
}
