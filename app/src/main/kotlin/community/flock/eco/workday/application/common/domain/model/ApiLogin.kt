package community.flock.eco.workday.application.common.domain.model

/**
 * A login of a program instead of a session of the website. The authentication or its principal
 * implements it, so that the audit trail can tell how a change came in.
 */
interface ApiLogin {
    val method: ApiLoginMethod

    /** The OAuth client that logged in, if the login names one. */
    val clientId: String?
}

enum class ApiLoginMethod {
    API_KEY,

    /** An access token of flock-auth. */
    ACCESS_TOKEN,
}
