package community.flock.eco.workday.application.user.exception

import community.flock.eco.workday.application.user.model.User

class UserAccountNotFoundForUserEmail(
    userEmail: String,
) : EcoUserException("User account for user $userEmail not found")
