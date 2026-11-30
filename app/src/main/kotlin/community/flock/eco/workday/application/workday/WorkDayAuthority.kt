package community.flock.eco.workday.application.workday

import community.flock.eco.workday.application.common.Authority

enum class WorkDayAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
    TOTAL_HOURS,
}
