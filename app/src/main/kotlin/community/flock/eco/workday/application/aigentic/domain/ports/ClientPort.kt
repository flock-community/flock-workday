package community.flock.eco.workday.application.aigentic.domain.ports

import community.flock.eco.workday.application.aigentic.domain.model.AigenticClient

/** The clients of the client slice, as the aigentic slice uses them. */
fun interface ClientPort {
    fun findAll(): List<AigenticClient>
}
