package community.flock.eco.workday.application.event.authority

import community.flock.eco.workday.application.common.authority.Authority

enum class EventAuthority : Authority {
    READ,
    SUBSCRIBE,
    WRITE,
    ADMIN,
}
