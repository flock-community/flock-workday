package community.flock.eco.workday.application.aigentic.domain.ports

import community.flock.eco.workday.application.aigentic.domain.model.AgentTrace
import community.flock.eco.workday.application.aigentic.domain.model.EmailCategory
import community.flock.eco.workday.application.aigentic.domain.model.IncomingEmail

fun interface EmailClassifierPort {
    /** The category of [email], classified in a run with [trace]. */
    fun classify(
        email: IncomingEmail,
        trace: AgentTrace,
    ): EmailCategory
}
