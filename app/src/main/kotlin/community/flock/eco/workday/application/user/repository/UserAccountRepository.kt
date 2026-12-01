package community.flock.eco.workday.application.user.repository

import community.flock.eco.workday.application.user.model.UserAccount
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserAccountRepository : JpaRepository<UserAccount, Long> {
    fun findByUserCode(code: String): Iterable<UserAccount>

    fun deleteByUserCode(code: String): Unit
}
