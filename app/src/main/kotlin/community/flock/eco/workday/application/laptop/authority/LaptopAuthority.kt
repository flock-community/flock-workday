package community.flock.eco.workday.application.laptop.authority

import community.flock.eco.workday.application.common.authority.Authority

enum class LaptopAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
