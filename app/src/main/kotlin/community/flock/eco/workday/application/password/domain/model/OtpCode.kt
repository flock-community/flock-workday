package community.flock.eco.workday.application.password.domain.model

/**
 * A one-time password for two-factor authentication. It is good for [period] seconds,
 * of which [remainingSeconds] are left; after that the next code has to be asked for.
 */
data class OtpCode(
    val code: String,
    val period: Int,
    val remainingSeconds: Int,
)
