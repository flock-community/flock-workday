package community.flock.eco.workday.application.document.domain.model

/**
 * A plain runtime exception: the domain cannot refer to FlockEcoException, which it extended
 * before documents had a domain of their own. Nothing throws it.
 */
class CannotConnectToObjectStore(
    ex: Exception,
) : RuntimeException("Cannot connect to object store", ex)
