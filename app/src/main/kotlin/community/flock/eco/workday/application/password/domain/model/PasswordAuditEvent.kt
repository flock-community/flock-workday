package community.flock.eco.workday.application.password.domain.model

import java.time.Instant

/** What can happen to a password entry that the audit trail keeps. */
enum class PasswordAuditAction {
    CREATED,
    UPDATED,

    /** Someone opened the password and the notes. */
    VIEWED,

    /** Someone asked a one-time password. */
    OTP_VIEWED,
    DELETED,

    /** An agent logged in with the entry, on its website. */
    AGENT_USED,
}

/**
 * One line of the audit trail of a password entry: who did what, and when. The trail
 * names the entry by its code and outlives it, so that a deleted password still shows
 * who used it. [userName] is only filled when the trail is read. When an agent logged in
 * with the entry, [agent] is its key and [userCode] the owner of the entry.
 */
data class PasswordAuditEvent(
    val entryCode: String,
    val action: PasswordAuditAction,
    val userCode: String,
    val at: Instant,
    val userName: String? = null,
    val agent: String? = null,
)
