package community.flock.eco.workday.application.cv.adapters.outbound.database

import community.flock.eco.workday.application.cv.domain.ports.CvTransactionPort
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

/**
 * The unit of work of the CV service. The service was a Spring bean with transactional
 * methods; as a plain class it asks for its transaction here, and the persistence
 * adapters it calls within [block] join it.
 */
@Component
class CvTransactionAdapter : CvTransactionPort {
    @Transactional
    override fun <T> inTransaction(block: () -> T): T = block()
}
