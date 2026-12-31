package community.flock.eco.workday.application.job.domain.services

import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.eco.workday.application.job.domain.model.JobClient
import community.flock.eco.workday.application.job.domain.model.JobForm
import community.flock.eco.workday.application.job.domain.model.JobInvalidInputException
import community.flock.eco.workday.application.job.domain.ports.AuditPort
import community.flock.eco.workday.application.job.domain.ports.ClientPort
import community.flock.eco.workday.application.job.domain.ports.JobPersistencePort
import community.flock.eco.workday.helpers.DirectTransaction
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit5.MockKExtension
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import java.time.Instant
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@ExtendWith(MockKExtension::class)
class JobServiceTest {
    @MockK
    lateinit var jobRepository: JobPersistencePort

    @MockK
    lateinit var clientPort: ClientPort

    @RelaxedMockK
    lateinit var audit: AuditPort

    private val transaction: TransactionPort = DirectTransaction

    @InjectMockKs
    lateinit var jobService: JobService

    private val saved = slot<Job>()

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
                    rateMin = 90.0,
                    rateMax = 100.0,
                    deadline = Instant.parse("2026-12-20T13:30:00Z"),
                ),
            )

        assertEquals(0, job.internalId)
        assertEquals("Kotlin developer", job.title)
        assertEquals("Build a backend", job.description)
        assertEquals(LocalDate.of(2027, 1, 1), job.startDate)
        assertEquals(LocalDate.of(2027, 12, 31), job.endDate)
        assertEquals(90.0, job.rateMin)
        assertEquals(100.0, job.rateMax)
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
        assertNull(job.rateMin)
        assertNull(job.rateMax)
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
    fun `update without a client code unlinks the client`() {
        val existing = Job(42, "abc", "Old", "Old description", null, null, null, null, JobClient(7, "acme", "Acme"))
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
            jobService.create(JobForm(title = "Architect", description = "Pays us", rateMin = -1.0))
        }
        assertThrows<JobInvalidInputException> {
            jobService.create(JobForm(title = "Architect", description = "Pays us", rateMax = -1.0))
        }
    }

    @Test
    fun `the highest rate may not be below the lowest, but may be the same or the only one`() {
        stubSave()
        val form = JobForm(title = "Architect", description = "A range")

        assertThrows<JobInvalidInputException> { jobService.create(form.copy(rateMin = 95.0, rateMax = 90.0)) }
        assertEquals(95.0, jobService.create(form.copy(rateMin = 95.0, rateMax = 95.0)).rateMax)
        assertNull(jobService.create(form.copy(rateMax = 95.0)).rateMin)
        assertNull(jobService.create(form.copy(rateMin = 95.0)).rateMax)
    }

    @Test
    fun `update keeps the id and code of the existing job`() {
        val existing = Job(42, "abc", "Old", "Old description", null, null, null, null)
        every { jobRepository.findByCodeForUpdate("abc") } returns existing
        stubSave()

        val job = jobService.update("abc", JobForm(title = "New", description = "New description", rateMin = 70.0, rateMax = 80.0))

        assertEquals(42, job?.internalId)
        assertEquals("abc", job?.code)
        assertEquals("New", job?.title)
        assertEquals(70.0, job?.rateMin)
        assertEquals(80.0, job?.rateMax)
    }

    @Test
    fun `create keeps the moment the job was created`() {
        stubSave()

        val before = Instant.now()
        val createdAt = jobService.create(JobForm(title = "Architect", description = "New")).createdAt

        assertNotNull(createdAt)
        assertTrue(createdAt in before..Instant.now())
    }

    @Test
    fun `update does not change the moment the job was created, also when it is not known`() {
        val createdAt = Instant.parse("2026-12-01T09:00:00Z")
        val known = Job(42, "abc", "Old", "Old description", null, null, null, null, createdAt = createdAt)
        every { jobRepository.findByCodeForUpdate("abc") } returnsMany listOf(known, known.copy(createdAt = null))
        stubSave()
        val form = JobForm(title = "New", description = "New description")

        assertEquals(createdAt, jobService.update("abc", form)?.createdAt)
        assertNull(jobService.update("abc", form)?.createdAt)
    }

    @Test
    fun `update of an unknown job is null`() {
        every { jobRepository.findByCodeForUpdate("nope") } returns null

        assertNull(jobService.update("nope", JobForm(title = "New", description = "New")))
    }
}
