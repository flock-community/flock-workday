package community.flock.eco.workday.application.client.domain.services

import community.flock.eco.workday.application.client.domain.model.Client
import community.flock.eco.workday.application.client.domain.model.ClientForm
import community.flock.eco.workday.application.client.domain.ports.AuditPort
import community.flock.eco.workday.application.client.domain.ports.ClientPersistencePort
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.TransactionPort

class ClientService(
    private val clientRepository: ClientPersistencePort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    fun findAll(): List<Client> = clientRepository.findAll()

    fun findAll(pageable: Pageable): Page<Client> = clientRepository.findAll(pageable)

    fun findByCode(code: String): Client? = clientRepository.findByCode(code)

    /** The clients with one of the internal [ids], in one go; an id without a client is left out. */
    fun findAllByInternalIds(ids: Collection<Long>): List<Client> = clientRepository.findAllByInternalIds(ids.toSet())

    fun create(form: ClientForm): Client =
        transaction.inTransaction {
            clientRepository.create(form).also { audit.record(old = null, new = it) }
        }

    fun update(
        code: String,
        form: ClientForm,
    ): Client? =
        transaction.inTransaction {
            clientRepository.findByCodeForUpdate(code)?.let { existing ->
                clientRepository.updateIfExists(code, form).also { audit.record(old = existing, new = it) }
            }
        }

    fun delete(code: String) {
        transaction.inTransaction {
            clientRepository.findByCodeForUpdate(code)?.let { existing ->
                clientRepository.deleteByCode(code)
                audit.record(old = existing, new = null)
            }
        }
    }
}
