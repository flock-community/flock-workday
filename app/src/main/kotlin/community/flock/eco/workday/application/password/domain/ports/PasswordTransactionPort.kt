package community.flock.eco.workday.application.password.domain.ports

/**
 * A unit of work on passwords: what is done to an entry and the line in the audit trail
 * about it are stored together, or not at all.
 */
interface PasswordTransactionPort {
    /** Runs [block]; what it stored is undone when it throws. */
    fun <T> inTransaction(block: () -> T): T
}
