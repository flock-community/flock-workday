package community.flock.eco.workday.application.event.adapters.outbound.database

import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventDay
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface EventDayRepository : JpaRepository<EventDay, Long> {
    @Query(
        "SELECT DISTINCT ed FROM EventDay ed " +
            "JOIN FETCH ed.event LEFT JOIN FETCH ed.days " +
            "WHERE ed.from <= :to AND (ed.to is null OR ed.to >= :from)",
    )
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<EventDay>

    @Query(
        "SELECT DISTINCT ed FROM EventDay ed " +
            "JOIN FETCH ed.event LEFT JOIN FETCH ed.days " +
            "WHERE ed.from <= :to AND (ed.to is null OR ed.to >= :from) AND ed.personId = :personId",
    )
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personId: Long,
    ): List<EventDay>

    // One row per person, so memory stays flat however many events exist.
    @Query(
        "SELECT ed.personId AS personId, MAX(ed.from) AS lastDate FROM EventDay ed " +
            "WHERE ed.event.type = :type GROUP BY ed.personId",
    )
    fun findLastDatePerPersonByEventType(type: EventType): List<PersonLastDate>

    fun findAllByEventCode(eventCode: String): List<EventDay>

    fun deleteByEventCode(eventCode: String)

    fun deleteByEventCodeAndPersonId(
        eventCode: String,
        personId: Long,
    )
}

interface PersonLastDate {
    val personId: Long
    val lastDate: LocalDate
}
