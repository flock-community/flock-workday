package community.flock.eco.workday.application.person.authority

import community.flock.eco.workday.application.common.authority.Authority

enum class PersonAuthority : Authority {
    ADMIN,
    READ,
    WRITE,
}
