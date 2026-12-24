package community.flock.eco.workday.application.audit.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.model.AbstractIdEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import org.hibernate.annotations.Immutable
import java.time.Instant
import java.util.UUID

/**
 * A line of the audit trail. It refers to the item, the person and the user with plain ids and
 * codes, not with relations: the line stays when they are gone. In PostgreSQL a trigger refuses
 * every change to a line (changelog 051).
 */
@Entity
@Immutable
class AuditLog(
    id: Long = 0,
    val occurredAt: Instant,
    val actorCode: String?,
    val actorName: String?,
    val route: String,
    val clientId: String?,
    val action: String,
    val itemType: String,
    val itemId: String,
    val itemCode: String?,
    val personUuid: String?,
    // Both are TEXT in the database (changelog 051); the length is for schemas Hibernate generates
    @Column(nullable = false, length = 10_000_000)
    val item: String,
    @Column(length = 10_000_000)
    val changes: String?,
    val requestId: UUID,
) : AbstractIdEntity(id)
