package community.flock.eco.workday.application.user.domain.model

class UserGroupForm(
    val name: String? = "",
    val users: Set<String>? = setOf(),
)
