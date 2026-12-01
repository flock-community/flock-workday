package community.flock.eco.workday.application.assignment.authority

import community.flock.eco.workday.application.common.authority.Authority

enum class AssignmentAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
