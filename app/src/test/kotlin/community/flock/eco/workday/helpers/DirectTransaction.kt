package community.flock.eco.workday.helpers

import community.flock.eco.workday.application.common.domain.ports.TransactionPort

/** For the test of a service without a database: just runs what is in the unit of work. */
object DirectTransaction : TransactionPort {
    override fun <T> inTransaction(block: () -> T): T = block()
}
