package community.flock.eco.workday.application.user.domain.services

import community.flock.eco.workday.application.user.domain.ports.AuthorityPort

class UserAuthorityService(
    private val authorityPort: AuthorityPort,
) {
    /** The names of all authorities, such as UserAuthority.READ. */
    fun allAuthorities(): List<String> = authorityPort.findAllNames()
}
