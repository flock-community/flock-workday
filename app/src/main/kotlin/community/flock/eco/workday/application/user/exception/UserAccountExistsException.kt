package community.flock.eco.workday.application.user.exception

import community.flock.eco.workday.application.user.model.User
import community.flock.eco.workday.application.user.model.UserAccount

class UserAccountExistsException(
    userAccount: UserAccount,
) : EcoUserException(
        "User account with email '${userAccount.user.email}' and already exists",
    )
