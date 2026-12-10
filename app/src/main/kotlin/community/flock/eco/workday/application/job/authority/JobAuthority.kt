package community.flock.eco.workday.application.job.authority

import community.flock.eco.workday.application.common.authority.Authority

enum class JobAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
