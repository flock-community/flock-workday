package community.flock.eco.workday.application.assignment.domain.ports

import community.flock.eco.workday.application.client.domain.model.Client

/** The clients of the client slice, as the assignment slice uses them. */
interface ClientPort {
    /** The client with [code], if there is one. */
    fun findByCode(code: String): Client?
}
