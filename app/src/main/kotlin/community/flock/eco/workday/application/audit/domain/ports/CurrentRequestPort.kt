package community.flock.eco.workday.application.audit.domain.ports

import community.flock.eco.workday.application.audit.domain.model.AuditRoute
import java.util.UUID

/** The request the application is working on. */
interface CurrentRequestPort {
    /** The same for everything within one request; outside a request a new one every time. */
    fun id(): UUID

    /** The code of the user who is logged in, if there is one. */
    fun userCode(): String?

    /** The way the request came in. */
    fun route(): AuditRoute

    /** The OAuth client the request came from, if it logged in with an access token. */
    fun clientId(): String?
}
