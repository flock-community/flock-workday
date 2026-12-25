package community.flock.eco.workday.application.audit.domain.model

/** A line as it is read back from the audit trail. */
data class AuditEntry(
    val id: Long,
    val line: AuditLine,
    val description: AuditDescription,
)

/** What the JSON of a line tells to somebody who reads it. */
data class AuditDescription(
    /** What the item is called, when it has something like a name. */
    val itemName: String?,
    /** The name of the person the item is about. */
    val personName: String?,
    val changes: List<AuditChange>,
)

/** A field that a change made different; [old] and [new] are JSON, and null when the field was not there. */
data class AuditChange(
    val path: String,
    val old: String?,
    val new: String?,
)
