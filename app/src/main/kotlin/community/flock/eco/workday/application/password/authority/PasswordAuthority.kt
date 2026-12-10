package community.flock.eco.workday.application.password.authority

import community.flock.eco.workday.application.common.authority.Authority

/**
 * READ lets someone see and use the passwords that are theirs or shared, WRITE lets them
 * add passwords and change those, ADMIN lets them delete a shared password of someone else.
 * No authority gives access to a password its owner did not share.
 */
enum class PasswordAuthority : Authority {
    READ,
    WRITE,
    ADMIN,
}
