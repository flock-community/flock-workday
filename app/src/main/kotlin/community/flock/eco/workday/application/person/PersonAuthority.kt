package community.flock.eco.workday.application.person

import community.flock.eco.workday.application.common.Authority

enum class PersonAuthority : Authority {
    ADMIN,
    READ,
    WRITE,
}
