package community.flock.eco.workday.application.user.exception

import community.flock.eco.workday.application.user.model.User

class UserAccountNotFoundForUserCode(
    userCode: String,
) : EcoUserException("User account for user $userCode not found")
