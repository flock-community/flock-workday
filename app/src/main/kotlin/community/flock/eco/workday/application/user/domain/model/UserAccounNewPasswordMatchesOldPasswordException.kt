package community.flock.eco.workday.application.user.domain.model

class UserAccounNewPasswordMatchesOldPasswordException : EcoUserException("New password can not be the same as your current password")
