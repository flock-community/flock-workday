package community.flock.eco.workday.application.unassignedhours.adapters.outbound.database

import community.flock.eco.workday.application.unassignedhours.adapters.outbound.database.model.UnassignedHours
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.Optional

@Repository
interface UnassignedHoursRepository : JpaRepository<UnassignedHours, Long> {
    fun findByCode(code: String): Optional<UnassignedHours>

    fun deleteByCode(code: String)

    fun findAllByPersonId(
        personId: Long,
        pageable: Pageable,
    ): Page<UnassignedHours>

    @Query("SELECT u FROM UnassignedHours u LEFT JOIN FETCH u.days WHERE u.from <= :to AND u.to >= :from")
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<UnassignedHours>

    @Query(
        """SELECT u
            FROM UnassignedHours u LEFT JOIN FETCH u.days
            WHERE u.from <= :to AND u.to >= :from
            AND u.personId = :personId
        """,
    )
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personId: Long,
    ): List<UnassignedHours>
}
