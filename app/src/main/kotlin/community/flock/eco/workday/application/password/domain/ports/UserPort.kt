package community.flock.eco.workday.application.password.domain.ports

/** The users of the user slice, as the password slice uses them: to name who is in the audit trail. */
interface UserPort {
    /** The name of the user with [code], if there is such a user and it has one. */
    fun findNameByCode(code: String): String?
}
