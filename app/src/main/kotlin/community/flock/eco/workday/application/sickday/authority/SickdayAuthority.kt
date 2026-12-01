package community.flock.eco.workday.application.sickday.authority

import community.flock.eco.workday.application.common.authority.Authority

enum class SickdayAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
