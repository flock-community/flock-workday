package community.flock.eco.workday.application.user.domain.model

/** A new API key: the only moment the plain key is known, the account keeps its hash. */
data class GeneratedKey(
    val id: Long,
    val plainKey: String,
    val label: String?,
)
