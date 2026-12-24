package community.flock.eco.workday.application.unassignedday.domain.services

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDay
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDayForm
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDayPerson
import community.flock.eco.workday.application.unassignedday.domain.ports.PersonPort
import community.flock.eco.workday.application.unassignedday.domain.ports.UnassignedDayMailPort
import community.flock.eco.workday.application.unassignedday.domain.ports.UnassignedDayPersistencePort
import community.flock.eco.workday.helpers.DirectTransaction
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.util.UUID
import kotlin.test.assertEquals

class UnassignedDayServiceTest {
    private val person = UnassignedDayPerson(1, UUID.randomUUID(), "John", "Doe", "john@doe", true, true, "john")
    private val repository = mockk<UnassignedDayPersistencePort>()
    private val personPort = mockk<PersonPort>()
    private val mail = mockk<UnassignedDayMailPort>(relaxed = true)
    private val service = UnassignedDayService(repository, personPort, mail, audit = mockk(relaxed = true), transaction = DirectTransaction)
    private val monday = LocalDate.of(2024, 6, 3)
    private val form = UnassignedDayForm(monday, monday, 8.0, null, null, ApprovalStatus.APPROVED, person.uuid)

    init {
        every { repository.save(any()) } answers { firstArg() }
        every { personPort.findByUuid(person.uuid) } returns person
    }

    @Test
    fun `new unassigned days are requested, and the administration is told`() {
        val created = service.create(form)

        assertEquals(ApprovalStatus.REQUESTED, created.status)
        verify(exactly = 1) { mail.sendNotification(created) }
    }

    @Test
    fun `the person is told of an update, unless they did it`() {
        val existing = UnassignedDay(1, "code", monday, monday, 8.0, null, null, ApprovalStatus.REQUESTED, person)
        every { repository.findByCodeForUpdate("code") } returns existing

        service.update("code", form, isUpdatedByOwner = true)
        verify(exactly = 0) { mail.sendUpdate(any()) }

        val approved = service.update("code", form, isUpdatedByOwner = false)
        assertEquals(ApprovalStatus.APPROVED, approved?.status)
        verify(exactly = 1) { mail.sendUpdate(approved!!) }
    }
}
