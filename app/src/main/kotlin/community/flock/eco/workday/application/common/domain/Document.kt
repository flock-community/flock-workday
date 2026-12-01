package community.flock.eco.workday.application.common.domain

import java.util.UUID

data class Document(
    val name: String,
    val file: UUID,
)
