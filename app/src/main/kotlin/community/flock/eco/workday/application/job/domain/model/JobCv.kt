package community.flock.eco.workday.application.job.domain.model

/** A CV as the job slice knows it: the one offered for a job, called [name], of the person called [personName]. */
data class JobCv(
    val internalId: Long,
    val code: String,
    val name: String,
    val personName: String,
)
