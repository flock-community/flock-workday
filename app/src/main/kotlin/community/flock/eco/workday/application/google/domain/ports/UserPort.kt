package community.flock.eco.workday.application.google.domain.ports

/** The users of the user slice, as the google slice uses them: to share a sheet with. */
interface UserPort {
    /** The email address of the user with [code], if there is such a user and it has at least one account. */
    fun findEmailOfUserWithAccount(code: String): String?
}
