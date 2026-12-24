package community.flock.eco.workday.application.client.adapters.outbound.database

import community.flock.eco.workday.application.client.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.client.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.client.domain.model.Client
import community.flock.eco.workday.application.client.domain.model.ClientForm
import community.flock.eco.workday.application.client.domain.ports.ClientPersistencePort
import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class ClientPersistenceAdapter(
    private val clientRepository: ClientRepository,
    private val entityManager: EntityManager,
) : ClientPersistencePort {
    override fun findAll(): List<Client> = clientRepository.findAll().map { it.toDomain() }

    override fun findAll(pageable: Pageable): Page<Client> =
        clientRepository
            .findAll(pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findByCode(code: String): Client? =
        clientRepository
            .findByCode(code)
            .toNullable()
            ?.toDomain()

    // It joins the transaction of the caller; without one there is nothing to hold the lock
    @Transactional
    override fun findByCodeForUpdate(code: String): Client? =
        clientRepository
            .findByCode(code)
            .toNullable()
            ?.let(entityManager::locked)
            ?.toDomain()

    override fun findAllByInternalIds(ids: Set<Long>): List<Client> =
        if (ids.isEmpty()) emptyList() else clientRepository.findAllById(ids).map { it.toDomain() }

    @Transactional
    override fun create(form: ClientForm): Client =
        clientRepository
            .save(form.toEntity())
            .toDomain()

    @Transactional
    override fun updateIfExists(
        code: String,
        form: ClientForm,
    ): Client? =
        clientRepository
            .findByCode(code)
            .toNullable()
            ?.let { clientRepository.save(form.toEntity(it)) }
            ?.toDomain()

    @Transactional
    override fun deleteByCode(code: String) = clientRepository.deleteByCode(code)
}
