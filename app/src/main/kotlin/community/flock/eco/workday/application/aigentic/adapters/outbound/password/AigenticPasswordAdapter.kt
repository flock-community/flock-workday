package community.flock.eco.workday.application.aigentic.adapters.outbound.password

import community.flock.eco.workday.application.aigentic.domain.model.AigenticAgent
import community.flock.eco.workday.application.aigentic.domain.model.WebLogin
import community.flock.eco.workday.application.aigentic.domain.ports.PasswordPort
import community.flock.eco.workday.application.password.domain.services.PasswordService
import org.springframework.stereotype.Component

// The agents take their logins from the domain service of the password slice: the login for the website, matched on its host
@Component
class AigenticPasswordAdapter(
    private val passwordService: PasswordService,
) : PasswordPort {
    override fun loginFor(
        agent: AigenticAgent,
        url: String,
    ): WebLogin? =
        passwordService.loginForAgent(agent.key, url)?.let {
            WebLogin(username = it.username.orEmpty(), password = it.password, otp = it.otp?.code)
        }
}
