package community.flock.eco.workday.application.user

class UserAccountExistsException(
    userAccount: UserAccount,
) : EcoUserException(
        "User account with email '${userAccount.user.email}' and already exists",
    )
