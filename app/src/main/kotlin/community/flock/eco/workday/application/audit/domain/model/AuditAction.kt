package community.flock.eco.workday.application.audit.domain.model

enum class AuditAction {
    CREATED,
    UPDATED,
    DELETED,

    /** A user logged in; nothing changed. */
    LOGGED_IN,
}
