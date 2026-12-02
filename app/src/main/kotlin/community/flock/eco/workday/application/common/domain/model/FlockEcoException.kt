package community.flock.eco.workday.application.common.domain.model

open class FlockEcoException
    @JvmOverloads
    constructor(
        msg: String,
        ex: Exception? = null,
    ) : RuntimeException(msg, ex)
