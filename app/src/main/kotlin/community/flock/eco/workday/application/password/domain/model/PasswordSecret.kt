package community.flock.eco.workday.application.password.domain.model

/** The secrets of a password entry, opened for someone who may see them. */
data class PasswordSecret(
    val password: String,
    val notes: String?,
) {
    override fun toString(): String = "PasswordSecret(***)"
}
