package community.flock.eco.workday.application.user.domain

interface UserPersistencePort {
    fun findByCode(code: String): User?
}
