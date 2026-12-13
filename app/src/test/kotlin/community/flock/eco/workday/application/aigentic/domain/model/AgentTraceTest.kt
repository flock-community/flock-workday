package community.flock.eco.workday.application.aigentic.domain.model

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class AgentTraceTest {
    private data class TestId(
        override val value: String,
    ) : MessageId

    @Test
    fun `the runs for an email form a tree under the sync of that email`() {
        val sync = AgentTrace.forEmail(TestId("18c2f"))
        val assignment = sync.child(AgentTrace.ASSIGNMENT_AGENT)
        val browser = assignment.child(AgentTrace.BROWSER_AGENT)

        assertEquals("email:18c2f", sync.traceId)
        assertEquals(AgentTrace.INBOX_SYNC, sync.agent)
        assertNull(sync.parentRunId)
        assertEquals(listOf("email:18c2f"), listOf(assignment, browser).map { it.traceId }.distinct())
        assertEquals(sync.runId, assignment.parentRunId)
        assertEquals(AgentTrace.INBOX_SYNC, assignment.parentAgent)
        assertEquals(assignment.runId, browser.parentRunId)
        assertEquals(AgentTrace.ASSIGNMENT_AGENT, browser.parentAgent)
        assertNotEquals(assignment.runId, assignment.child(AgentTrace.BROWSER_AGENT).runId.also { assertNotEquals(browser.runId, it) })
    }

    @Test
    fun `tells where a run stands`() {
        val run = AgentTrace("email:a", AgentTrace.BROWSER_AGENT, "b1", AgentTrace.ASSIGNMENT_AGENT, "a1")

        assertEquals("browser-agent run b1 of email:a, started by assignment-agent run a1", run.toString())
    }
}
