package community.flock.eco.workday.application.client

import community.flock.eco.workday.application.common.Authority

enum class ClientAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
