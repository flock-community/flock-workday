package community.flock.eco.workday.application.client.domain.ports

import community.flock.eco.workday.application.client.domain.model.Client
import community.flock.eco.workday.application.client.domain.model.ClientForm
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable

interface ClientPersistencePort {
    fun findAll(): List<Client>

    fun findAll(pageable: Pageable): Page<Client>

    fun findByCode(code: String): Client?

    /** As [findByCode], locked until the end of the unit of work: what the audit trail compares a change with. */
    fun findByCodeForUpdate(code: String): Client?

    fun findAllByInternalIds(ids: Set<Long>): List<Client>

    fun create(form: ClientForm): Client

    fun updateIfExists(
        code: String,
        form: ClientForm,
    ): Client?

    fun deleteByCode(code: String)
}
