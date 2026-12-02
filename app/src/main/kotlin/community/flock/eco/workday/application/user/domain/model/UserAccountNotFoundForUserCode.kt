package community.flock.eco.workday.application.user.domain.model

class UserAccountNotFoundForUserCode(
    userCode: String,
) : EcoUserException("User account for user $userCode not found")
