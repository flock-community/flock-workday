package community.flock.eco.workday.application.user.domain.model

/**
 * A plain runtime exception: the domain cannot refer to FlockEcoException, which it extended
 * before. Nothing handled it as a FlockEcoException other than the advice of this slice.
 */
open class EcoUserException(
    msg: String,
) : RuntimeException(msg)
