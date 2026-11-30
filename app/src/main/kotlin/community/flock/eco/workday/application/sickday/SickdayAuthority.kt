package community.flock.eco.workday.application.sickday

import community.flock.eco.workday.application.common.Authority

enum class SickdayAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
