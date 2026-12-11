package community.flock.eco.workday.application.aigentic.adapters.outbound.database.model

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import java.time.Instant

@Entity
class ProcessedEmail(
    @EmbeddedId
    val messageId: ProcessedEmailId,
    val processedAt: Instant,
)
