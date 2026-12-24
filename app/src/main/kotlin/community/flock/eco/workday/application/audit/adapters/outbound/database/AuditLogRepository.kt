package community.flock.eco.workday.application.audit.adapters.outbound.database

import community.flock.eco.workday.application.audit.adapters.outbound.database.model.AuditLog
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
interface AuditLogRepository : JpaRepository<AuditLog, Long> {
    fun existsByActorCodeAndActionAndRouteAndClientIdAndOccurredAtGreaterThanEqual(
        actorCode: String,
        action: String,
        route: String,
        clientId: String?,
        occurredAt: Instant,
    ): Boolean
}
