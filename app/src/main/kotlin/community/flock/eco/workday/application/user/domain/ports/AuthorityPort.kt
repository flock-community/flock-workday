package community.flock.eco.workday.application.user.domain.ports

interface AuthorityPort {
    /** The names of all authorities the application knows, such as UserAuthority.READ. */
    fun findAllNames(): List<String>
}
