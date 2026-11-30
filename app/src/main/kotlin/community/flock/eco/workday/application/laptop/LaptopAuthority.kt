package community.flock.eco.workday.application.laptop

import community.flock.eco.workday.application.common.Authority

enum class LaptopAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
