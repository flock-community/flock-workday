package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.AigenticAgent
import community.flock.eco.workday.application.aigentic.domain.model.StedinRequest
import community.flock.eco.workday.application.aigentic.domain.model.WebReadException
import community.flock.eco.workday.application.aigentic.domain.ports.PasswordPort
import community.flock.eco.workday.application.aigentic.domain.ports.StedinRequestExtractorPort
import community.flock.eco.workday.application.aigentic.domain.ports.StedinVmsPort
import java.net.URI

/**
 * The Stedin agent: logs into the Stedin VMS with the login the password manager grants it,
 * opens a request and reads its details out of the page.
 */
class StedinRequestService(
    private val passwords: PasswordPort,
    private val vms: StedinVmsPort,
    private val extractor: StedinRequestExtractorPort,
) {
    /** The request at [url]; throws a WebReadException when it cannot be read. */
    fun read(url: String): StedinRequest {
        if (!isStedinVms(url)) throw WebReadException("$url is not a page of the Stedin VMS")
        val login =
            passwords.loginFor(AigenticAgent.STEDIN_VMS, url)
                ?: throw WebReadException(
                    "No login for the Stedin VMS is granted to the agent ${AigenticAgent.STEDIN_VMS.key} in the password manager",
                )
        return extractor.extract(url, vms.readRequest(url, login))
    }

    companion object {
        const val HOST = "stedin-vms.my.site.com"

        fun isStedinVms(url: String): Boolean =
            runCatching { URI(url.trim()) }
                .getOrNull()
                ?.let { it.scheme.equals("https", ignoreCase = true) && it.host.equals(HOST, ignoreCase = true) }
                ?: false
    }
}
