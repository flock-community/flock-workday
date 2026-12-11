package community.flock.eco.workday.application.aigentic.domain.ports

import community.flock.eco.workday.application.aigentic.domain.model.AigenticAgent
import community.flock.eco.workday.application.aigentic.domain.model.WebLogin

/** The password manager of the password slice, as the agents use it. */
fun interface PasswordPort {
    /** The login of the password manager for the website of [url] (matched on its host), for [agent]; null when it has none. */
    fun loginFor(
        agent: AigenticAgent,
        url: String,
    ): WebLogin?
}
