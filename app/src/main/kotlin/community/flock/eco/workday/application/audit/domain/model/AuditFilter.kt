package community.flock.eco.workday.application.audit.domain.model

import java.time.LocalDate
import java.util.UUID

/** Which lines of the audit trail to find; what is null does not matter. */
data class AuditFilter(
    val userCode: String? = null,
    /** A type also finds the types under it: `CONTRACT` finds `CONTRACT_INTERNAL`. */
    val itemType: String? = null,
    val itemId: String? = null,
    val personUuid: UUID? = null,
    /** The first and the last day. */
    val from: LocalDate? = null,
    val to: LocalDate? = null,
    val action: AuditAction? = null,
    val route: AuditRoute? = null,
)
