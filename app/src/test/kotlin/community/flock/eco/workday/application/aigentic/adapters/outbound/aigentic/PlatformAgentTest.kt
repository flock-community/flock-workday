package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import org.junit.jupiter.api.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlatformAgentTest {
    @Test
    fun `publishes the runs only with a name and a secret`() {
        assertTrue(PlatformAgent("workday-agents", "s3cret").publishes)
        assertFalse(PlatformAgent("workday-agents", "").publishes)
        assertFalse(PlatformAgent("", "s3cret").publishes)
        assertFalse(PlatformAgent(" ", " ").publishes)
    }

    @Test
    fun `logs whether it publishes, without failing`() {
        listOf(PlatformAgent("workday-agents", "s3cret"), PlatformAgent("workday-agents", ""), PlatformAgent("", "")).forEach {
            it.logPublishing()
        }
    }
}
