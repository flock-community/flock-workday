package community.flock.eco.workday.application.common.exception

open class FlockEcoException
    @JvmOverloads
    constructor(
        msg: String,
        ex: Exception? = null,
    ) : RuntimeException(msg, ex)
