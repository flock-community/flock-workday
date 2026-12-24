package community.flock.eco.workday.application.contract.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.UnsortablePropertyException
import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPageOf
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.page
import community.flock.eco.workday.application.common.adapters.outbound.database.refersToOtherSlice
import community.flock.eco.workday.application.common.adapters.outbound.database.sortedBy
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
import community.flock.eco.workday.application.contract.domain.ports.PersonPort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.Contract as ContractEntity
import org.springframework.data.domain.Pageable as SpringPageable

// A contract refers to its person by id only: the persons come from the person slice, through the
// person port of the contract slice, loaded in one go for a list of contracts.
@Component
@Transactional
class ContractPersistenceAdapter(
    private val contractRepository: ContractRepository,
    private val personPort: PersonPort,
    private val entityManager: EntityManager,
) : ContractPersistencePort {
    override fun findAll(pageable: Pageable): Page<Contract> =
        if (pageable.sort.refersToOtherSlice()) {
            contractRepository.findAll().toDomain().sortedAndPaged(pageable)
        } else {
            contractRepository
                .findAll(pageable.toEntity())
                .toDomainPageOf { it.toDomain() }
        }

    override fun findByCode(code: String): Contract? =
        contractRepository
            .findByCode(code)
            .toNullable()
            ?.let { listOf(it).toDomain().single() }

    override fun findByCodeForUpdate(code: String): Contract? =
        contractRepository
            .findByCode(code)
            .toNullable()
            ?.let(entityManager::locked)
            ?.let { listOf(it).toDomain().single() }

    override fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<Contract> = findAllByPerson(personPort.findByUuid(personUuid), pageable)

    override fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<Contract> = findAllByPerson(personPort.findByUserCode(userCode), pageable)

    private fun findAllByPerson(
        person: ContractPerson?,
        pageable: Pageable,
    ): Page<Contract> =
        when {
            person == null -> Page(totalPages = 0, totalElements = 0, content = emptyList())
            pageable.sort.refersToOtherSlice() ->
                contractRepository
                    .findAllByPersonId(person.internalId, SpringPageable.unpaged())
                    .content
                    .toDomain(person)
                    .sortedAndPaged(pageable)
            else ->
                contractRepository
                    .findAllByPersonId(person.internalId, pageable.toEntity())
                    .toDomainPageOf { it.toDomain(person) }
        }

    override fun findAllByToBetween(
        start: LocalDate?,
        end: LocalDate?,
    ): List<Contract> =
        contractRepository
            .findAllByToBetween(start, end)
            .toList()
            .toDomain()

    override fun findAllByToAfterOrToNull(
        to: LocalDate,
        pageable: Pageable,
    ): Page<Contract> =
        if (pageable.sort.refersToOtherSlice()) {
            contractRepository
                .findAllByToAfterOrToNull(to, SpringPageable.unpaged())
                .content
                .toDomain()
                .sortedAndPaged(pageable)
        } else {
            contractRepository
                .findAllByToAfterOrToNull(to, pageable.toEntity())
                .toDomainPageOf { it.toDomain() }
        }

    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Contract> =
        contractRepository
            .findAllActive(from, to)
            .toDomain()

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Contract> {
        val person = personPort.findByUuid(personUuid) ?: return emptyList()
        return contractRepository
            .findAllActiveByPerson(from, to, person.internalId)
            .toDomain(person)
    }

    override fun save(contract: InternalContract): InternalContract =
        contractRepository
            .save(contract.toEntity())
            .toDomain(contract.person)

    override fun save(contract: ExternalContract): ExternalContract =
        contractRepository
            .save(contract.toEntity())
            .toDomain(contract.person)

    override fun save(contract: ManagementContract): ManagementContract =
        contractRepository
            .save(contract.toEntity())
            .toDomain(contract.person)

    override fun save(contract: ServiceContract): ServiceContract =
        contractRepository
            .save(contract.toEntity())
            .toDomain()

    override fun deleteByCode(code: String) = contractRepository.deleteByCode(code)

    /**
     * The domain contracts of [this] entities, with their persons loaded in one go. When all of
     * them are of one [person] that is known already, the persons are not loaded.
     */
    private fun Iterable<ContractEntity>.toDomain(person: ContractPerson? = null): List<Contract> {
        val entities = toList()
        val persons =
            person?.let { mapOf(it.internalId to it) }
                ?: personPort.findAllByInternalIds(entities.mapNotNull { it.personId }.toSet()).associateBy { it.internalId }
        return entities.map { it.toDomain(it.personId?.let(persons::get)) }
    }

    /** [this] contracts sorted and paged in memory, for a sort on a property of the person. */
    private fun List<Contract>.sortedAndPaged(pageable: Pageable): Page<Contract> =
        sortedBy(pageable.sort.orEmpty()) { contract, property ->
            when (property) {
                "person.firstname" -> contract.person?.firstname
                "person.lastname" -> contract.person?.lastname
                "from" -> contract.from
                "to" -> contract.to
                "id" -> contract.internalId
                "code" -> contract.code
                "type" -> contract.type
                else -> throw UnsortablePropertyException(property)
            }
        }.page(pageable.page, pageable.size)
}
