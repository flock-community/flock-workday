package community.flock.eco.workday.application.audit.authority

import community.flock.eco.workday.application.common.authority.Authority

/** READ gives access to the whole audit trail, whatever else someone may see. Nobody can change it. */
enum class AuditAuthority : Authority {
    READ,
}
