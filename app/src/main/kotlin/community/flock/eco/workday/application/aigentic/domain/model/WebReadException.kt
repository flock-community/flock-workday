package community.flock.eco.workday.application.aigentic.domain.model

/** Thrown when a website cannot be read, such as when the browser service is not set up or a login is refused. */
class WebReadException(
    override val message: String,
) : RuntimeException(message)
