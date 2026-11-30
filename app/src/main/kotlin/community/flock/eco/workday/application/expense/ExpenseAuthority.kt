package community.flock.eco.workday.application.expense

import community.flock.eco.workday.application.common.Authority

enum class ExpenseAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
