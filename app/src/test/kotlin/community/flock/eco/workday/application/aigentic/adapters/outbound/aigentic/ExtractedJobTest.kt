package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import org.junit.jupiter.api.Test
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ExtractedJobTest {
    private val job = ExtractedJob(asksForWork = true, title = "Support Analist", description = "IT")

    @Test
    fun `a deadline with a time is that moment in Dutch time`() {
        // Winter time, UTC+1
        assertEquals(Instant.parse("2026-12-18T11:00:00Z"), "2026-12-18T12:00".toDeadlineOrNull())
        // Summer time, UTC+2
        assertEquals(Instant.parse("2027-06-01T07:30:00Z"), "2027-06-01T09:30".toDeadlineOrNull())
    }

    @Test
    fun `a deadline without a time is the end of that day`() {
        assertEquals(Instant.parse("2026-12-18T22:59:00Z"), " 2026-12-18 ".toDeadlineOrNull())
    }

    @Test
    fun `a job without a deadline, or with one that is no date, has none`() {
        assertNull(job.toEmailJob()!!.deadline)
        assertNull(job.copy(deadline = "").toEmailJob()!!.deadline)
        assertNull(job.copy(deadline = "volgende week").toEmailJob()!!.deadline)
        assertEquals(Instant.parse("2026-12-18T11:00:00Z"), job.copy(deadline = "2026-12-18T12:00").toEmailJob()!!.deadline)
    }
}
