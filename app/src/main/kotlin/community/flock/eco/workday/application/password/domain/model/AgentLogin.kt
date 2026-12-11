package community.flock.eco.workday.application.password.domain.model

/**
 * A login of the password manager, opened for an agent that the owner of the entry granted
 * it: the [password], and the one-time password that is valid right now when the entry has
 * two-factor authentication set up.
 */
data class AgentLogin(
    val entryCode: String,
    val url: String,
    val username: String?,
    val password: String,
    val otp: OtpCode?,
) {
    // The login holds a password, so it stays out of logs and error messages
    override fun toString(): String = "AgentLogin(entryCode=$entryCode, url=$url, username=$username)"
}
