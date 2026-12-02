package community.flock.eco.workday.application.user.domain.ports

interface PasswordHashPort {
    fun hash(password: String): String

    fun matches(
        password: String,
        hash: String?,
    ): Boolean
}
