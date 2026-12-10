package community.flock.eco.workday.application.password.adapters.outbound.database

import community.flock.eco.workday.application.password.adapters.outbound.database.model.PasswordAudit
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PasswordAuditRepository : JpaRepository<PasswordAudit, Long> {
    fun findTop200ByEntryCodeOrderByOccurredAtDescIdDesc(entryCode: String): List<PasswordAudit>
}
