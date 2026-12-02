package community.flock.eco.workday.application.workday.domain.services

import community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.anAssignment
import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.assignment.domain.ports.AssignmentPersistencePort
import community.flock.eco.workday.application.workday.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.workday.adapters.outbound.database.model.aWorkDay
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.model.aWorkDayForm
import community.flock.eco.workday.application.workday.domain.ports.WorkDayMailPort
import community.flock.eco.workday.application.workday.domain.ports.WorkDayPersistencePort
import io.mockk.Called
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class WorkDayServiceTest {
    private val workDayRepository: WorkDayPersistencePort = mockk()
    private val assignmentRepository: AssignmentPersistencePort = mockk()
    private val workDayMailService: WorkDayMailPort = mockk()

    private val service =
        WorkDayService(
            workDayRepository,
            assignmentRepository,
            workDayMailService,
        )

    @Nested
    inner class Notifications {
        private val assignment: Assignment = anAssignment().toDomain()
        private val workDay: WorkDay = aWorkDay().toDomain()
        private val form = aWorkDayForm()
        private val workDayCode = workDay.code

        @BeforeEach
        fun beforeEach() {
            every { workDayRepository.findByCode(workDayCode) } returns workDay
            every { assignmentRepository.findByCode(form.assignmentCode) } returns assignment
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
