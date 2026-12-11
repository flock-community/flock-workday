package community.flock.eco.workday.application.aigentic.domain.model

/** A login an agent got from the password manager, with the one-time password that is valid now when the website asks one. */
data class WebLogin(
    val username: String,
    val password: String,
    val otp: String?,
) {
    // The login holds a password, so it stays out of logs and error messages
    override fun toString(): String = "WebLogin(username=$username)"
}
