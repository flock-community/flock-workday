package community.flock.eco.workday.application.client.domain.services

import community.flock.eco.workday.application.client.domain.model.Client
import community.flock.eco.workday.application.client.domain.model.ClientForm
import community.flock.eco.workday.application.client.domain.ports.ClientPersistencePort
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable

class ClientService(
    private val clientRepository: ClientPersistencePort,
) {
    fun findAll(): List<Client> = clientRepository.findAll()

    fun findAll(pageable: Pageable): Page<Client> = clientRepository.findAll(pageable)

    fun findByCode(code: String): Client? = clientRepository.findByCode(code)

    /** The clients with one of the internal [ids], in one go; an id without a client is left out. */
    fun findAllByInternalIds(ids: Collection<Long>): List<Client> = clientRepository.findAllByInternalIds(ids.toSet())

    fun create(form: ClientForm): Client = clientRepository.create(form)

    fun update(
        code: String,
        form: ClientForm,
    ): Client? = clientRepository.updateIfExists(code, form)

    fun delete(code: String) = clientRepository.deleteByCode(code)
}
