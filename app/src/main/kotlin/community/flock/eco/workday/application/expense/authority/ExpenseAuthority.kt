package community.flock.eco.workday.application.expense.authority

import community.flock.eco.workday.application.common.authority.Authority

enum class ExpenseAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
