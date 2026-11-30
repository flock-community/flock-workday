package community.flock.eco.workday.application.project

import community.flock.eco.workday.application.common.Authority

enum class ProjectAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
