package community.flock.eco.workday.application.aigentic.domain.ports

import community.flock.eco.workday.application.aigentic.domain.model.AigenticAgent
import community.flock.eco.workday.application.aigentic.domain.model.WebLogin

/** The password manager of the password slice, as the agents use it. */
fun interface PasswordPort {
    /** The login [agent] was granted for the website of [url], or null when its owner granted none. */
    fun loginFor(
        agent: AigenticAgent,
        url: String,
    ): WebLogin?
}
