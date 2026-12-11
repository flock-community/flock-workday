package community.flock.eco.workday.application.aigentic.domain.ports

import community.flock.eco.workday.application.aigentic.domain.model.WebLogin

/** The Stedin VMS, the website where Stedin puts its requests for temporary workers. */
fun interface StedinVmsPort {
    /** Logs in with [login] and gives the text of the request at [url]; throws a WebReadException when that does not work. */
    fun readRequest(
        url: String,
        login: WebLogin,
    ): String
}
