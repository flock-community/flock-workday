package community.flock.eco.workday.application.client.domain

import community.flock.eco.workday.application.common.domain.Page
import community.flock.eco.workday.application.common.domain.Pageable

interface ClientPersistencePort {
    fun findAll(): List<Client>

    fun findAll(pageable: Pageable): Page<Client>

    fun findByCode(code: String): Client?

    fun create(form: ClientForm): Client

    fun updateIfExists(
        code: String,
        form: ClientForm,
    ): Client?

    fun deleteByCode(code: String)
}
