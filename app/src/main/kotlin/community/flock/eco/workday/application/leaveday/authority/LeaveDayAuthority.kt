package community.flock.eco.workday.application.leaveday.authority

import community.flock.eco.workday.application.common.authority.Authority

enum class LeaveDayAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
