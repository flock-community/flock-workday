package community.flock.eco.workday.application.password.adapters.outbound.database

import community.flock.eco.workday.application.password.adapters.outbound.database.model.PasswordEntry
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface PasswordEntryRepository : JpaRepository<PasswordEntry, Long> {
    fun findByCode(code: String): PasswordEntry?

    @Query("select p from PasswordEntry p where p.ownerCode = :userCode or p.shared = true")
    fun findAllVisibleTo(
        userCode: String,
        pageable: Pageable,
    ): Page<PasswordEntry>

    /** [pattern] is a lower case LIKE pattern with `\` as the escape character. */
    @Query(
        """
        select p from PasswordEntry p
        where (p.ownerCode = :userCode or p.shared = true)
          and (lower(p.name) like :pattern escape '\'
            or lower(p.url) like :pattern escape '\'
            or lower(p.username) like :pattern escape '\')
        """,
    )
    fun searchAllVisibleTo(
        userCode: String,
        pattern: String,
        pageable: Pageable,
    ): Page<PasswordEntry>

    @Query("select p from PasswordEntry p where lower(p.url) like concat('%', :host, '%')")
    fun findAllWithUrlContaining(host: String): List<PasswordEntry>

    fun deleteByCode(code: String)
}
