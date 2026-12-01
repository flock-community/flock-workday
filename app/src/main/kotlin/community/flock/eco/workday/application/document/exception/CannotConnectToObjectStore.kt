package community.flock.eco.workday.application.document.exception

import community.flock.eco.workday.application.common.exception.FlockEcoException

class CannotConnectToObjectStore(
    ex: Exception,
) : FlockEcoException("Cannot connect to object store", ex)
