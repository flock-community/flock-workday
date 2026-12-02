package community.flock.eco.workday.application.user.domain.model

/** An account together with the user it belongs to: who logs in, and with what. */
data class UserWithAccount<out T : UserAccount>(
    val user: User,
    val account: T,
)
