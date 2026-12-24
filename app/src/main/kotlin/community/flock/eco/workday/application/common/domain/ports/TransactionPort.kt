package community.flock.eco.workday.application.common.domain.ports

/**
 * A unit of work: what is stored within it is stored together, or not at all. A domain service
 * that changes something puts the change and its line in the audit trail in one.
 */
interface TransactionPort {
    /** Runs [block]; what it stored is undone when it throws. Within another unit of work it joins that one. */
    fun <T> inTransaction(block: () -> T): T
}
