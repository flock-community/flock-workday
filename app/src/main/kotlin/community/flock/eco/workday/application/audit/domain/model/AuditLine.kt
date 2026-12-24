package community.flock.eco.workday.application.audit.domain.model

import java.time.Instant
import java.util.UUID

/** One change to one item: who made it, when, how, and what it was. A line is only ever added. */
data class AuditLine(
    val occurredAt: Instant,
    /** Null when nobody was logged in, such as for a task of the system itself. */
    val actor: AuditActor?,
    val route: AuditRoute,
    /** The OAuth client that sent the change, when it came with an access token. */
    val clientId: String?,
    val action: AuditAction,
    val itemType: String,
    /** The id that stays with the item for as long as it exists. */
    val itemId: String,
    val content: AuditContent,
    /** The same for everything one request changed. */
    val requestId: UUID,
)
