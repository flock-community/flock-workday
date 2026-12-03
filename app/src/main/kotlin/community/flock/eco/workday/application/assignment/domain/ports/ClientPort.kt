package community.flock.eco.workday.application.assignment.domain.ports

import community.flock.eco.workday.application.assignment.domain.model.AssignmentClient

/** The clients of the client slice, as the assignment slice uses them. */
interface ClientPort {
    /** The client with [code], if there is one. */
    fun findByCode(code: String): AssignmentClient?

    /** The clients with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<AssignmentClient>
}
