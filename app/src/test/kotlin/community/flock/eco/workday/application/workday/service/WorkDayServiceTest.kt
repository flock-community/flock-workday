package community.flock.eco.workday.application.workday.service

import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.Assignment
import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.anAssignment
import community.flock.eco.workday.application.assignment.service.AssignmentEntityFinder
import community.flock.eco.workday.application.email.service.WorkdayEmailService
import community.flock.eco.workday.application.workday.form.aWorkDayForm
import community.flock.eco.workday.application.workday.model.WorkDay
import community.flock.eco.workday.application.workday.model.aWorkDay
import community.flock.eco.workday.application.workday.repository.WorkDayRepository
import io.mockk.Called
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.Optional

private const val BUCKET_NAME = "some-bucket-name"

class WorkDayServiceTest {
    private val workDayRepository: WorkDayRepository = mockk()
    private val assignmentEntityFinder: AssignmentEntityFinder = mockk()
    private val emailService: WorkdayEmailService = mockk()
    private val entityManager: EntityManager = mockk()

    private val service =
        WorkDayService(
            workDayRepository,
            assignmentEntityFinder,
            entityManager,
            emailService,
            BUCKET_NAME,
        )

    @Nested
    inner class Notifications {
        private val assignment: Assignment = anAssignment()
        private val workDay: WorkDay = aWorkDay(assignment)
        private val form = aWorkDayForm()
        private val workDayCode = workDay.code

        @BeforeEach
        fun beforeEach() {
            every { workDayRepository.findByCode(workDayCode) } returns Optional.of(workDay)
            every { assignmentEntityFinder.findByCode(form.assignmentCode) } returns assignment
            every { workDayRepository.save(workDay) } returns workDay
            every { emailService.sendUpdate(workDay) } returns Unit
        }

        @Test
        fun `Do not send notification when updating own work day`() {
            service.update(workDayCode, form, true)
            verify { emailService wasNot Called }
        }

        @Test
        fun `Send notification when updating someone else's work day`() {
            service.update(workDayCode, form, false)
            verify { emailService.sendUpdate(workDay) }
        }
    }
}
