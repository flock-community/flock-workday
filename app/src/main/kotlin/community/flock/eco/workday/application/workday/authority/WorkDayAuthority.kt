package community.flock.eco.workday.application.workday.authority

import community.flock.eco.workday.application.common.authority.Authority

enum class WorkDayAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
    TOTAL_HOURS,
}
