package community.flock.eco.workday.application.user.domain.model

class UserAccountNotFoundForUserEmail(
    userEmail: String,
) : EcoUserException("User account for user $userEmail not found")
