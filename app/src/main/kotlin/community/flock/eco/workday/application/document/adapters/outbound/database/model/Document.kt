package community.flock.eco.workday.application.document.adapters.outbound.database.model

import jakarta.persistence.Embeddable
import java.util.UUID

@Embeddable
class Document(
    val name: String,
    val file: UUID,
)
