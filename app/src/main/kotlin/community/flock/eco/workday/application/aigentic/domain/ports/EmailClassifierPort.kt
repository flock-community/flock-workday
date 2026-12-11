package community.flock.eco.workday.application.aigentic.domain.ports

import community.flock.eco.workday.application.aigentic.domain.model.EmailCategory
import community.flock.eco.workday.application.aigentic.domain.model.IncomingEmail

fun interface EmailClassifierPort {
    fun classify(email: IncomingEmail): EmailCategory
}
