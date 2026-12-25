package community.flock.eco.workday.application.audit.domain.model

/** What a line in the audit trail holds of the item, taken from the domain objects. */
data class AuditContent(
    /** The code (or uuid) of the item, when it has one. */
    val itemCode: String?,
    /** The uuid of the person the item is about, when it is about one person. */
    val personUuid: String?,
    /** The full item as JSON, as it was before the change; null when it was created. */
    val old: String?,
    /** The full item as JSON, as it is after the change; null when it was deleted. */
    val new: String?,
    /** What the change did, as a JSON array of `path`, `old` and `new`; null when it was no update, or nothing differs. */
    val changes: String?,
)
