package community.flock.eco.workday.application.aigentic.domain.model

/** A client as the aigentic slice knows it: one an agent can say an email is from. */
data class AigenticClient(
    val code: String,
    val name: String,
)
