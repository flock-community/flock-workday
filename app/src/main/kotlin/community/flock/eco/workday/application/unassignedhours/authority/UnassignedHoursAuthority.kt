package community.flock.eco.workday.application.unassignedhours.authority

import community.flock.eco.workday.application.common.authority.Authority

/** [READ] shows someone their own unassigned hours; [ADMIN] shows those of everyone, and registers them. */
enum class UnassignedHoursAuthority : Authority {
    READ,
    ADMIN,
}
