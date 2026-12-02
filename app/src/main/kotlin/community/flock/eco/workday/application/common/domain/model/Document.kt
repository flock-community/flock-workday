package community.flock.eco.workday.application.common.domain.model

import java.util.UUID

data class Document(
    val name: String,
    val file: UUID,
)
