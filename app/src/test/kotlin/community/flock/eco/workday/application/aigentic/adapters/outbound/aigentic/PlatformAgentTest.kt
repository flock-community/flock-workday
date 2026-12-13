package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import org.junit.jupiter.api.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlatformAgentTest {
    private fun agent(
        name: String,
        secret: String,
    ) = PlatformAgent("assignment agent", "aigentic-job", name, secret)

    @Test
    fun `publishes the runs only with a name and a secret`() {
        assertTrue(agent("workday-assignment-agent", "s3cret").publishes)
        assertFalse(agent("workday-assignment-agent", "").publishes)
        assertFalse(agent("", "s3cret").publishes)
        assertFalse(agent(" ", " ").publishes)
    }

    @Test
    fun `logs whether it publishes, without failing`() {
        listOf(agent("workday-assignment-agent", "s3cret"), agent("workday-assignment-agent", ""), agent("", "")).forEach {
            it.logPublishing()
        }
    }
}
