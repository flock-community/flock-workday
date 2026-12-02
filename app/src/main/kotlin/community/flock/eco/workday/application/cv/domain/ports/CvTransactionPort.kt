package community.flock.eco.workday.application.cv.domain.ports

/**
 * A unit of work on CVs: saving a CV also keeps a revision and brings its copies along,
 * and either all of that is stored or none of it.
 */
interface CvTransactionPort {
    /** Runs [block]; what it stored is undone when it throws. */
    fun <T> inTransaction(block: () -> T): T
}
