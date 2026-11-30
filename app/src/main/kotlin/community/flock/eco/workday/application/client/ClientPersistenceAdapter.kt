package community.flock.eco.workday.application.client

import community.flock.eco.workday.application.common.toDomainPage
import community.flock.eco.workday.application.common.toEntity
import community.flock.eco.workday.application.common.toNullable
import community.flock.eco.workday.domain.client.Client
import community.flock.eco.workday.domain.client.ClientForm
import community.flock.eco.workday.domain.client.ClientPersistencePort
import community.flock.eco.workday.domain.common.Page
import community.flock.eco.workday.domain.common.Pageable
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class ClientPersistenceAdapter(
    private val clientRepository: ClientRepository,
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
            ?.let { clientRepository.save(form.toEntity(it.id)) }
            ?.toDomain()

    @Transactional
    override fun deleteByCode(code: String) = clientRepository.deleteByCode(code)
}
