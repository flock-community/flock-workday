package community.flock.eco.workday.application.job.domain.model

/** A client as the job slice knows it: who asks for the work. */
data class JobClient(
    val internalId: Long,
    val code: String,
    val name: String,
)
