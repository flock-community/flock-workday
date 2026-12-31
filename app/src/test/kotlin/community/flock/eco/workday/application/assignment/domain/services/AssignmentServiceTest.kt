package community.flock.eco.workday.application.assignment.domain.services

import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.assignment.domain.model.AssignmentForm
import community.flock.eco.workday.application.assignment.domain.model.AssignmentJob
import community.flock.eco.workday.application.assignment.domain.model.AssignmentJobNotFoundException
import community.flock.eco.workday.application.assignment.domain.model.AssignmentPaging
import community.flock.eco.workday.application.job.domain.services.JobService
import community.flock.eco.workday.helpers.CreateHelper
import community.flock.eco.workday.helpers.DataHelper
import jakarta.persistence.EntityManager
import jakarta.transaction.Transactional
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@Transactional
class AssignmentServiceTest(
    @Autowired val assignmentService: AssignmentService,
    @Autowired val dataHelper: DataHelper,
    @Autowired val createHelper: CreateHelper,
    @Autowired private val jobService: JobService,
    @Autowired private val entityManager: EntityManager,
) : WorkdayIntegrationTest() {
    @Test
    fun `when passing a date, find assigments with to date after`() {
        val to = LocalDate.of(2021, 12, 31)

        val data = dataHelper.createAssignmentData().mapValues { assignmentService.findByCode(it.value.code)!! }

        val res = assignmentService.findAllByToAfterOrToNull(to, AssignmentPaging.Paged(page = 0, size = 10))

        assertEquals(5, res.content.size)
        assertTrue(res.content.contains(data["in3"]))
        assertTrue(res.content.contains(data["in4"]))
        assertTrue(res.content.contains(data["in5"]))
        assertTrue(res.content.contains(data["in6"]))
        assertTrue(res.content.contains(data["out3"]))
        assertFalse(res.content.contains(data["in1"]))
        assertFalse(res.content.contains(data["in2"]))
        assertFalse(res.content.contains(data["out1"]))
        assertFalse(res.content.contains(data["out2"]))
    }

    @Test
    fun `an assignment keeps its code when it is updated`() {
        val form =
            AssignmentForm(
                personId = createHelper.createPersonEntity().uuid,
                clientCode = createHelper.createClient().code,
                hourlyRate = 95.0,
                hoursPerWeek = 36,
                role = "Software engineer",
                from = LocalDate.of(2026, 1, 1),
                to = null,
            )
        val assignment = assignmentService.create(form)

        val updated = assignmentService.update(assignment.code, form.copy(hourlyRate = 100.0))

        assertEquals(assignment.copy(hourlyRate = 100.0), updated)
        assertEquals(updated, assignmentService.findByCode(assignment.code))
    }

    @Test
    fun `an assignment has the job of its form, until the job is deleted or the form names none`() {
        val job = createHelper.createJob(title = "Kotlin developer")
        val form =
            AssignmentForm(
                personId = createHelper.createPersonEntity().uuid,
                clientCode = createHelper.createClient().code,
                hourlyRate = 95.0,
                hoursPerWeek = 36,
                role = "Software engineer",
                from = LocalDate.of(2026, 1, 1),
                to = null,
                jobCode = job.code,
            )
        val expected = AssignmentJob(job.internalId, job.code, "Kotlin developer")

        val unlinked = assignmentService.create(form)
        val kept = assignmentService.create(form)

        assertEquals(expected, unlinked.job)
        assertEquals(expected, assignmentService.findByCode(unlinked.code)?.job)
        assertNull(assignmentService.update(unlinked.code, form.copy(jobCode = null))?.job)

        jobService.deleteByCode(job.code)
        entityManager.flush()
        entityManager.clear()
        val left = assignmentService.findByCode(kept.code)
        assertNotNull(left)
        assertNull(left.job)
    }

    // The failure rolls its transaction back, so it may not be that of the test
    @Test
    @Transactional(Transactional.TxType.NOT_SUPPORTED)
    fun `an assignment cannot have a job that does not exist`() {
        val form =
            AssignmentForm(
                personId = createHelper.createPerson().uuid,
                clientCode = createHelper.createClient().code,
                hourlyRate = 95.0,
                hoursPerWeek = 36,
                role = "Software engineer",
                from = LocalDate.of(2026, 1, 1),
                to = null,
                jobCode = "nope",
            )

        assertFailsWith<AssignmentJobNotFoundException> { assignmentService.create(form) }
    }
}
