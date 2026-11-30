package community.flock.eco.workday.application.user

class UserGroupForm(
    val name: String? = "",
    val users: Set<String>? = setOf(),
)
