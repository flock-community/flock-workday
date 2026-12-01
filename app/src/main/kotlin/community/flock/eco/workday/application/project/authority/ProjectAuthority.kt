package community.flock.eco.workday.application.project.authority

import community.flock.eco.workday.application.common.authority.Authority

enum class ProjectAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
