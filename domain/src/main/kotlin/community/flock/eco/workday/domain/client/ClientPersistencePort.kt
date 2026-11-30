package community.flock.eco.workday.domain.client

import community.flock.eco.workday.domain.common.Page
import community.flock.eco.workday.domain.common.Pageable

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
