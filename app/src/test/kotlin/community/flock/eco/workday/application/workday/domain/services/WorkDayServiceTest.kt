package community.flock.eco.workday.application.workday.domain.services

import community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.assignment.domain.model.anAssignment
import community.flock.eco.workday.application.workday.adapters.outbound.assignment.toWorkDayAssignment
import community.flock.eco.workday.application.workday.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.model.WorkDayAssignment
import community.flock.eco.workday.application.workday.domain.model.aWorkDay
import community.flock.eco.workday.application.workday.domain.model.aWorkDayForm
import community.flock.eco.workday.application.workday.domain.ports.AssignmentPort
import community.flock.eco.workday.application.workday.domain.ports.WorkDayMailPort
import community.flock.eco.workday.application.workday.domain.ports.WorkDayPersistencePort
import community.flock.eco.workday.helpers.DirectTransaction
import io.mockk.Called
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class WorkDayServiceTest {
    private val workDayRepository: WorkDayPersistencePort = mockk()
    private val assignmentPort: AssignmentPort = mockk()
    private val workDayMailService: WorkDayMailPort = mockk()

    private val service =
        WorkDayService(
            workDayRepository,
            assignmentPort,
            workDayMailService,
            audit = mockk(relaxed = true),
            transaction = DirectTransaction,
        )

    @Nested
    inner class Notifications {
        private val assignment: WorkDayAssignment = anAssignment().toWorkDayAssignment()
        private val workDay: WorkDay = aWorkDay()
        private val form = aWorkDayForm()
        private val workDayCode = workDay.code

        @BeforeEach
        fun beforeEach() {
            every { workDayRepository.findByCodeForUpdate(workDayCode) } returns workDay
            every { assignmentPort.findByCode(form.assignmentCode) } returns assignment
            // The work day that is saved is the existing one with the values of the form
            every {
                workDayRepository.save(match { it.internalId == workDay.internalId && it.code == workDay.code })
            } returns workDay
            every { workDayMailService.sendUpdate(workDay) } returns Unit
        }

        @Test
        fun `Do not send notification when updating own work day`() {
            service.update(workDayCode, form, true)
            verify { workDayMailService wasNot Called }
        }

        @Test
        fun `Send notification when updating someone else's work day`() {
            service.update(workDayCode, form, false)
            verify { workDayMailService.sendUpdate(workDay) }
        }
    }
}
