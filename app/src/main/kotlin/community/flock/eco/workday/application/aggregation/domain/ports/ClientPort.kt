package community.flock.eco.workday.application.aggregation.domain.ports

import community.flock.eco.workday.application.client.domain.model.Client

/** The clients of the client slice, as the aggregation slice uses them. */
interface ClientPort {
    /** All clients. */
    fun findAll(): List<Client>
}
