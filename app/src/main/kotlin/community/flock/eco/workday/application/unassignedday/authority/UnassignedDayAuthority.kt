package community.flock.eco.workday.application.unassignedday.authority

import community.flock.eco.workday.application.common.authority.Authority

enum class UnassignedDayAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
