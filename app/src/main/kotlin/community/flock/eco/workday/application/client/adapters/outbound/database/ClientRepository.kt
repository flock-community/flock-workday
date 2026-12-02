package community.flock.eco.workday.application.client.adapters.outbound.database

import community.flock.eco.workday.application.client.adapters.outbound.database.model.Client
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface ClientRepository : JpaRepository<Client, Long> {
    fun findByCode(code: String): Optional<Client>

    fun deleteByCode(code: String)
}
