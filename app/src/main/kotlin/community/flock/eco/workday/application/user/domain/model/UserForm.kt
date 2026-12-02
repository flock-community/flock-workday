package community.flock.eco.workday.application.user.domain.model

class UserForm(
    val name: String?,
    val email: String,
    val authorities: Set<String> = setOf(),
)
