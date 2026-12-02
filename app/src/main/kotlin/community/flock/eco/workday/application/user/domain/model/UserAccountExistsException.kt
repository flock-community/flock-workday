package community.flock.eco.workday.application.user.domain.model

class UserAccountExistsException(
    userAccount: UserWithAccount<*>,
) : EcoUserException(
        "User account with email '${userAccount.user.email}' and already exists",
    )
