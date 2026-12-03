package community.flock.eco.workday.application.event.domain.services

import community.flock.eco.workday.application.event.domain.model.EventPersonName
import community.flock.eco.workday.application.event.domain.model.EventType
import community.flock.eco.workday.application.event.domain.model.HackTimeContract
import community.flock.eco.workday.application.event.domain.ports.ContractPort
import community.flock.eco.workday.application.event.domain.ports.EventPersistencePort
import community.flock.eco.workday.application.event.domain.ports.PersonPort
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.time.LocalDate
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNull

@ExtendWith(MockKExtension::class)
class PeriodicReviewServiceTest {
    @MockK
    lateinit var personPort: PersonPort

    @MockK
    lateinit var contractPort: ContractPort

    @MockK
    lateinit var eventRepository: EventPersistencePort

    @InjectMockKs
    lateinit var service: PeriodicReviewService

    private val before = LocalDate.of(2026, 12, 9)

    @Test
    fun `lists persons with a review that is due by the given date, leaving out those without one`() {
        val never = person(1, "never")
        val overdue = person(2, "overdue")
        val dueSoon = person(3, "soon")
        val notYet = person(4, "notyet")
        val planned = person(5, "planned")

        every { personPort.findAllActiveNames() } returns listOf(notYet, dueSoon, planned, overdue, never)
        every { eventRepository.findLastDatePerPersonByEventType(EventType.PERIODIC_REVIEW) } returns
            mapOf(
                lastDate(2, LocalDate.of(2026, 3, 1)),
                lastDate(3, LocalDate.of(2026, 6, 1)),
                lastDate(4, LocalDate.of(2026, 7, 1)),
                lastDate(5, LocalDate.of(2026, 11, 15)),
            )

        val result = service.findAllDue(before)

        assertEquals(listOf("overdue", "soon"), result.map { it.person.firstname })
        assertEquals(LocalDate.of(2026, 3, 1), result[0].lastReview)
        assertEquals(LocalDate.of(2026, 9, 1), result[0].dueDate)
        assertEquals(LocalDate.of(2026, 12, 1), result[1].dueDate)
    }

    @Test
    fun `lists every internal person with their last review, those without one first`() {
        val never = person(1, "never")
        val recent = person(2, "recent")
        val longAgo = person(3, "longago")
        val alsoNever = person(4, "alsonever")

        val external = person(6, "external")

        every { personPort.findAllActiveNames() } returns listOf(recent, never, external, longAgo, alsoNever)
        every { contractPort.findAllActiveInternal(before, before) } returns
            listOf(recent, never, longAgo, alsoNever, longAgo).map { HackTimeContract(it.uuid, before, null, 0) }
        every { eventRepository.findLastDatePerPersonByEventType(EventType.PERIODIC_REVIEW) } returns
            mapOf(
                lastDate(2, LocalDate.of(2026, 9, 1)),
                lastDate(3, LocalDate.of(2026, 1, 1)),
                // Not internal, so not listed.
                lastDate(5, LocalDate.of(2026, 2, 1)),
            )

        val result = service.findAllInternal(before)

        assertEquals(listOf("alsonever", "never", "longago", "recent"), result.map { it.person.firstname })
        assertNull(result[0].lastReview)
        assertNull(result[0].dueDate)
        assertEquals(LocalDate.of(2026, 1, 1), result[2].lastReview)
        assertEquals(LocalDate.of(2026, 7, 1), result[2].dueDate)
    }

    private fun person(
        id: Long,
        firstname: String,
    ) = EventPersonName(internalId = id, uuid = UUID.randomUUID(), firstname = firstname, lastname = "doe")

    private fun lastDate(
        personId: Long,
        date: LocalDate,
    ) = personId to date
}
