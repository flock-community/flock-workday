package community.flock.eco.workday.application.audit.domain.model

/** What a line in the audit trail holds of the item, taken from the domain objects. */
data class AuditContent(
    /** The code (or uuid) of the item, when it has one. */
    val itemCode: String?,
    /** The uuid of the person the item is about, when it is about one person. */
    val personUuid: String?,
    /** The full item as JSON: as it was before the change, or as it was created. */
    val item: String,
    /** What the change did, as a JSON array of `path`, `old` and `new`; null when nothing differs. */
    val changes: String?,
)
