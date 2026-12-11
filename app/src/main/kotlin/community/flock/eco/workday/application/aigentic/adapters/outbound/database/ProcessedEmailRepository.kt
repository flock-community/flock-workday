package community.flock.eco.workday.application.aigentic.adapters.outbound.database

import community.flock.eco.workday.application.aigentic.adapters.outbound.database.model.ProcessedEmail
import community.flock.eco.workday.application.aigentic.adapters.outbound.database.model.ProcessedEmailId
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ProcessedEmailRepository : JpaRepository<ProcessedEmail, ProcessedEmailId> {
    fun findAllByMessageIdValueIn(messageIds: Collection<String>): List<ProcessedEmail>
}
