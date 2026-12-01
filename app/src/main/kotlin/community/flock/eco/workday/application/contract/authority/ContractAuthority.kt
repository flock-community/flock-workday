package community.flock.eco.workday.application.contract.authority

import community.flock.eco.workday.application.common.authority.Authority

enum class ContractAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
