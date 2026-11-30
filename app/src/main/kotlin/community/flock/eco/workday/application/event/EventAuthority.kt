package community.flock.eco.workday.application.event

import community.flock.eco.workday.application.common.Authority

enum class EventAuthority : Authority {
    READ,
    SUBSCRIBE,
    WRITE,
    ADMIN,
}
