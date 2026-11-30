package community.flock.eco.workday.application.user

class UserAccountNotFoundForUserCode(
    userCode: String,
) : EcoUserException("User account for user $userCode not found")
