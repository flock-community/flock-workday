package community.flock.eco.workday.application.leaveday

import community.flock.eco.workday.application.common.Authority

enum class LeaveDayAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
