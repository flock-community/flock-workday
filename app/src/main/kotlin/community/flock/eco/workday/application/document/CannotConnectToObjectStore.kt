package community.flock.eco.workday.application.document

import community.flock.eco.workday.application.common.FlockEcoException

class CannotConnectToObjectStore(
    ex: Exception,
) : FlockEcoException("Cannot connect to object store", ex)
