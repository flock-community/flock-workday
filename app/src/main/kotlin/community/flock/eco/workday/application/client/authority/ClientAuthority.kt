package community.flock.eco.workday.application.client.authority

import community.flock.eco.workday.application.common.authority.Authority

enum class ClientAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
