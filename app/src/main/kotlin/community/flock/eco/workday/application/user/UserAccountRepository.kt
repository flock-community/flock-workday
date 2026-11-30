package community.flock.eco.workday.application.user

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserAccountRepository : JpaRepository<UserAccount, Long> {
    fun findByUserCode(code: String): Iterable<UserAccount>

    fun deleteByUserCode(code: String): Unit
}
