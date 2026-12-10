package community.flock.eco.workday.application.mocks

import community.flock.eco.workday.application.password.domain.model.PasswordActor
import community.flock.eco.workday.application.password.domain.model.PasswordEntryForm
import community.flock.eco.workday.application.password.domain.services.PasswordService
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component

/** Made-up logins: no real website, password or one-time password key. */
@Component
@ConditionalOnProperty(prefix = "flock.eco.workday", name = ["develop"])
class LoadPasswordData(
    private val passwordService: PasswordService,
    private val loadPersonData: LoadPersonData,
    loadData: LoadData,
) {
    init {
        loadData.load {
            create(
                email = "bert@sesam.straat",
                name = "Sesamstraat intranet",
                url = "https://intranet.sesam.straat/login",
                username = "flock",
                password = "koekjes-zijn-lekker-42",
                otp = "JBSWY3DPEHPK3PXP",
                notes = "Shared login of the team. Recovery codes: 1111-2222, 3333-4444",
                shared = true,
            )
            create(
                email = "bert@sesam.straat",
                name = "Duivenvereniging",
                url = "https://duiven.sesam.straat",
                username = "bert",
                password = "roekoe-roekoe",
            )
            create(
                email = "tommy@sesam.straat",
                name = "Hondenschool",
                url = "https://hondenschool.sesam.straat",
                username = "tommy",
                password = "woef-woef-woef",
                otp = "otpauth://totp/Hondenschool:tommy?secret=GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ&digits=6&period=30",
            )
        }
    }

    private fun create(
        email: String,
        name: String,
        url: String,
        username: String,
        password: String,
        otp: String? = null,
        notes: String? = null,
        shared: Boolean = false,
    ) = passwordService.create(
        PasswordActor(userCode = loadPersonData.findPersonByUserEmail(email).user!!.code),
        PasswordEntryForm(name = name, url = url, username = username, password = password, otp = otp, notes = notes, shared = shared),
    )
}
