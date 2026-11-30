package community.flock.eco.workday.application.assignment

import community.flock.eco.workday.application.common.Authority

enum class AssignmentAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
