package community.flock.eco.workday.application.common.domain.model

/**
 * Marks a property that gives access, such as the hash of a password. The audit trail tells that
 * it changed, but never holds its value.
 */
@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
annotation class AuditSecret
