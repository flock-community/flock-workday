package community.flock.eco.workday.application.password.adapters.outbound.database

import community.flock.eco.workday.application.password.domain.ports.PasswordTransactionPort
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

/** The unit of work of the password service; the persistence adapters it calls within [block] join it. */
@Component
class PasswordTransactionAdapter : PasswordTransactionPort {
    @Transactional
    override fun <T> inTransaction(block: () -> T): T = block()
}
