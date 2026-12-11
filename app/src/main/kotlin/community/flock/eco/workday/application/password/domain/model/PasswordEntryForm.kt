package community.flock.eco.workday.application.password.domain.model

/**
 * What someone fills in for a password entry. [otp] is the set-up key of the two-factor
 * authentication, as a base32 secret or as the otpauth:// address behind the QR code.
 * When an entry is changed, leaving [otp] out keeps the one-time passwords as they are;
 * [removeOtp] takes them off. [agents] are the keys of the agents that may log in with
 * the entry; leaving it out keeps the agents as they are.
 */
data class PasswordEntryForm(
    val name: String,
    val url: String? = null,
    val username: String? = null,
    val password: String,
    val otp: String? = null,
    val removeOtp: Boolean = false,
    val notes: String? = null,
    val shared: Boolean = false,
    val agents: Set<String>? = null,
) {
    // The form holds a password, so it stays out of logs and error messages
    override fun toString(): String = "PasswordEntryForm(name='$name', url=$url, username=$username, shared=$shared, agents=$agents)"
}
