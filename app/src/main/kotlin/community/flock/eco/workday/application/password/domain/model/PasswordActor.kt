package community.flock.eco.workday.application.password.domain.model

/**
 * Who asks the password manager for something: a person in the browser, or an agent that
 * acts for a user. [userCode] is the code of that user, [admin] says they may delete the
 * shared passwords of others.
 */
data class PasswordActor(
    val userCode: String,
    val admin: Boolean = false,
)
