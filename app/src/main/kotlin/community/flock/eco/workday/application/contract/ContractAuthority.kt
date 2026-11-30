package community.flock.eco.workday.application.contract

import community.flock.eco.workday.application.common.Authority

enum class ContractAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
