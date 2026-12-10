package community.flock.eco.workday.application.job.domain.model

/** Thrown when a job form cannot be turned into a valid job. */
class JobInvalidInputException(
    override val message: String,
) : RuntimeException(message)
