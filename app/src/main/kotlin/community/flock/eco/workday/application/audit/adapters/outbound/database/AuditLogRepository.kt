package community.flock.eco.workday.application.audit.adapters.outbound.database

import community.flock.eco.workday.application.audit.adapters.outbound.database.model.AuditLog
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
interface AuditLogRepository :
    JpaRepository<AuditLog, Long>,
    JpaSpecificationExecutor<AuditLog> {
    fun existsByActorCodeAndActionAndRouteAndClientIdAndOccurredAtGreaterThanEqual(
        actorCode: String,
        action: String,
        route: String,
        clientId: String?,
        occurredAt: Instant,
    ): Boolean

    /** The latest line of everyone who has one, without the item on it. */
    @Query(
        """
        SELECT a.actorCode AS code, a.actorName AS name FROM AuditLog a
        WHERE a.id IN (SELECT MAX(b.id) FROM AuditLog b WHERE b.actorCode IS NOT NULL GROUP BY b.actorCode)
        """,
    )
    fun findAllActors(): List<Actor>

    interface Actor {
        val code: String
        val name: String?
    }
}
