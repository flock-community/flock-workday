package community.flock.eco.workday.application.job.domain.services

import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.eco.workday.application.job.domain.model.JobAssignment
import community.flock.eco.workday.application.job.domain.model.JobClient
import community.flock.eco.workday.application.job.domain.model.JobCv
import community.flock.eco.workday.application.job.domain.model.JobForm
import community.flock.eco.workday.application.job.domain.model.JobInvalidInputException
import community.flock.eco.workday.application.job.domain.ports.AssignmentPort
import community.flock.eco.workday.application.job.domain.ports.AuditPort
import community.flock.eco.workday.application.job.domain.ports.ClientPort
import community.flock.eco.workday.application.job.domain.ports.CvPort
import community.flock.eco.workday.application.job.domain.ports.JobPersistencePort
import community.flock.eco.workday.helpers.DirectTransaction
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit5.MockKExtension
import io.mockk.slot
import io.mockk.verify
import java.time.Instant
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MockKExtension::class)
class JobServiceTest {
    @MockK
    lateinit var jobRepository: JobPersistencePort

    @MockK
    lateinit var clientPort: ClientPort

    @MockK
    lateinit var assignmentPort: AssignmentPort

    @MockK
    lateinit var cvPort: CvPort

    @RelaxedMockK
    lateinit var audit: AuditPort

    private val transaction: TransactionPort = DirectTransaction

    @InjectMockKs
    lateinit var jobService: JobService

    private val saved = slot<Job>()

    private val assignment = JobAssignment(8, "work", "Architect", LocalDate.of(2027, 1, 1), null, "Acme", "Ann Lee")

    private val cv = JobCv(9, "cv", "CV Acme", "Ann Lee")

    private fun stubSave() {
        every { jobRepository.save(capture(saved)) } answers { saved.captured }
    }

    @Test
    fun `create trims the text and keeps the optional fields`() {
        stubSave()

        val job =
            jobService.create(
                JobForm(
                    title = "  Kotlin developer ",
                    description = " Build a backend ",
                    startDate = LocalDate.of(2027, 1, 1),
                    endDate = LocalDate.of(2027, 12, 31),
                    rate = 100.0,
                    deadline = Instant.parse("2026-12-20T13:30:00Z"),
                ),
            )

        assertEquals(0, job.internalId)
        assertEquals("Kotlin developer", job.title)
        assertEquals("Build a backend", job.description)
        assertEquals(LocalDate.of(2027, 1, 1), job.startDate)
        assertEquals(LocalDate.of(2027, 12, 31), job.endDate)
        assertEquals(100.0, job.rate)
        assertEquals(Instant.parse("2026-12-20T13:30:00Z"), job.deadline)
    }

    @Test
    fun `create trims the reference, and a blank one is none`() {
        stubSave()

        assertEquals("SRQ177963", jobService.create(JobForm(title = "Analist", description = "IT", reference = " SRQ177963 ")).reference)
        assertNull(jobService.create(JobForm(title = "Analist", description = "IT", reference = "  ")).reference)
    }

    @Test
    fun `a job does not need dates or a rate`() {
        stubSave()

        val job = jobService.create(JobForm(title = "Architect", description = "To be agreed"))

        assertNull(job.startDate)
        assertNull(job.endDate)
        assertNull(job.rate)
        assertNull(job.client)
        assertNull(job.reference)
        assertNull(job.deadline)
    }

    @Test
    fun `a job is linked to the client with the code in the form`() {
        val client = JobClient(7, "acme", "Acme")
        every { clientPort.findByCode("acme") } returns client
        stubSave()

        val job = jobService.create(JobForm(title = "Architect", description = "For Acme", clientCode = "acme"))

        assertEquals(client, job.client)
    }

    @Test
    fun `a job may not be linked to a client that does not exist`() {
        every { clientPort.findByCode("nope") } returns null

        val error =
            assertThrows<JobInvalidInputException> {
                jobService.create(JobForm(title = "Architect", description = "For nobody", clientCode = "nope"))
            }
        assertEquals("client nope does not exist", error.message)
        verify(exactly = 0) { jobRepository.save(any()) }
    }

    @Test
    fun `a job is linked to the assignment and the CV with the codes in the form`() {
        every { assignmentPort.findByCode("work") } returns assignment
        every { cvPort.findByCode("cv") } returns cv
        stubSave()

        val job = jobService.create(JobForm(title = "Architect", description = "x", assignmentCode = "work", cvCode = "cv"))

        assertEquals(assignment, job.assignment)
        assertEquals(cv, job.cv)
    }

    @Test
    fun `a job may not be linked to an assignment or a CV that does not exist`() {
        every { assignmentPort.findByCode("nope") } returns null
        every { cvPort.findByCode("nope") } returns null

        listOf(
            JobForm(title = "Architect", description = "x", assignmentCode = "nope") to "assignment nope does not exist",
            JobForm(title = "Architect", description = "x", cvCode = "nope") to "cv nope does not exist",
        ).forEach { (form, message) ->
            assertEquals(message, assertThrows<JobInvalidInputException> { jobService.create(form) }.message)
        }
        verify(exactly = 0) { jobRepository.save(any()) }
    }

    @Test
    fun `update without an assignment or CV code unlinks them`() {
        val existing = Job(42, "abc", "Old", "Old description", null, null, null, assignment = assignment, cv = cv)
        every { jobRepository.findByCodeForUpdate("abc") } returns existing
        stubSave()

        val job = jobService.update("abc", JobForm(title = "Old", description = "Old description"))

        assertNull(job?.assignment)
        assertNull(job?.cv)
        verify { audit.record(old = existing, new = job) }
    }

    @Test
    fun `update without a client code unlinks the client`() {
        val existing = Job(42, "abc", "Old", "Old description", null, null, null, JobClient(7, "acme", "Acme"))
        every { jobRepository.findByCodeForUpdate("abc") } returns existing
        stubSave()

        val job = jobService.update("abc", JobForm(title = "Old", description = "Old description"))

        assertNull(job?.client)
    }

    @Test
    fun `a job may not end before it starts`() {
        assertThrows<JobInvalidInputException> {
            jobService.create(
                JobForm(
                    title = "Architect",
                    description = "Backwards",
                    startDate = LocalDate.of(2027, 2, 1),
                    endDate = LocalDate.of(2027, 1, 31),
                ),
            )
        }
        verify(exactly = 0) { jobRepository.save(any()) }
    }

    @Test
    fun `a job may not pay a negative rate`() {
        assertThrows<JobInvalidInputException> {
            jobService.create(JobForm(title = "Architect", description = "Pays us", rate = -1.0))
        }
    }

    @Test
    fun `update keeps the id and code of the existing job`() {
        val existing = Job(42, "abc", "Old", "Old description", null, null, null)
        every { jobRepository.findByCodeForUpdate("abc") } returns existing
        stubSave()

        val job = jobService.update("abc", JobForm(title = "New", description = "New description", rate = 80.0))

        assertEquals(42, job?.internalId)
        assertEquals("abc", job?.code)
        assertEquals("New", job?.title)
        assertEquals(80.0, job?.rate)
    }

    @Test
    fun `update of an unknown job is null`() {
        every { jobRepository.findByCodeForUpdate("nope") } returns null

        assertNull(jobService.update("nope", JobForm(title = "New", description = "New")))
    }
}
