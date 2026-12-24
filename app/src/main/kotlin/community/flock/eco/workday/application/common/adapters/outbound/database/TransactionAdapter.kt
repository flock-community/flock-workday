package community.flock.eco.workday.application.common.adapters.outbound.database

import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

/** The persistence adapters that are called within [inTransaction] join its transaction. */
@Component
class TransactionAdapter : TransactionPort {
    @Transactional
    override fun <T> inTransaction(block: () -> T): T = block()
}
