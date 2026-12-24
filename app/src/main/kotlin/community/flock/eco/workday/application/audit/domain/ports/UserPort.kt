package community.flock.eco.workday.application.audit.domain.ports

/** The users of the user slice, as the audit slice uses them. */
fun interface UserPort {
    fun findNameByCode(code: String): String?
}
