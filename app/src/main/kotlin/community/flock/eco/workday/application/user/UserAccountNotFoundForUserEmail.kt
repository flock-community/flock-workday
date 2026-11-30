package community.flock.eco.workday.application.user

class UserAccountNotFoundForUserEmail(
    userEmail: String,
) : EcoUserException("User account for user $userEmail not found")
