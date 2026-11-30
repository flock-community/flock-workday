package community.flock.eco.workday.application.workday

import jakarta.persistence.Embeddable
import java.util.UUID

@Embeddable
class WorkDaySheet(
    val name: String,
    val file: UUID,
)
