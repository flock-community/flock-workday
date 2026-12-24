package community.flock.eco.workday.application.unassignedday.adapters.outbound.database

import community.flock.eco.workday.application.common.domain.model.Status
import community.flock.eco.workday.application.unassignedday.adapters.outbound.database.model.UnassignedDay
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.Optional

@Repository
interface UnassignedDayRepository : JpaRepository<UnassignedDay, Long> {
    fun findByCode(code: String): Optional<UnassignedDay>

    fun deleteByCode(code: String)

    fun findAllByPersonId(
        personId: Long,
        pageable: Pageable,
    ): Page<UnassignedDay>

    fun findAllByStatus(status: Status): List<UnassignedDay>

    @Query("SELECT u FROM UnassignedDay u LEFT JOIN FETCH u.days WHERE u.from <= :to AND u.to >= :from")
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<UnassignedDay>

    @Query(
        """SELECT u
            FROM UnassignedDay u LEFT JOIN FETCH u.days
            WHERE u.from <= :to AND u.to >= :from
            AND u.personId = :personId
        """,
    )
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personId: Long,
    ): List<UnassignedDay>
}
