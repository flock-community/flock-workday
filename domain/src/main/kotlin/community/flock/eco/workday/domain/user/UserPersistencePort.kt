package community.flock.eco.workday.domain.user

interface UserPersistencePort {
    fun findByCode(code: String): User?
}
