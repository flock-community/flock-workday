package community.flock.eco.workday.application.aigentic.domain.ports

import community.flock.eco.workday.application.aigentic.domain.model.StedinRequest

/** The Stedin agent: reads the details of a request out of the text of its page in the Stedin VMS. */
fun interface StedinRequestExtractorPort {
    fun extract(
        url: String,
        page: String,
    ): StedinRequest
}
