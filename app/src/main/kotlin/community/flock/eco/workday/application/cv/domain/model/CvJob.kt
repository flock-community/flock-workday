package community.flock.eco.workday.application.cv.domain.model

/** A job as the cv slice knows it: the request the CV is offered for. */
data class CvJob(
    val internalId: Long,
    val code: String,
    val title: String,
)
