package community.flock.eco.workday.application.aigentic.domain.model

import java.util.UUID

/**
 * Where a run of an agent stands among the runs for one email, so that the runs refer to each other:
 * the [traceId] of the email, the [agent] and the [runId] of this run, and the agent and the run that
 * started it. For an email the tree is
 *
 *     inbox-sync                  the sync that handles the email (the root, not an agent itself)
 *     ├── inbox-classifier        sorts the email
 *     └── assignment-agent        turns a job email into a job
 *         └── browser-agent       reads a link of the email, once per link
 *
 * Every run carries its trace, and an agent that starts another one names the run it started.
 */
data class AgentTrace(
    val traceId: String,
    val agent: String,
    val runId: String,
    val parentAgent: String? = null,
    val parentRunId: String? = null,
) {
    /** The trace of a run of [agent] that this run starts. */
    fun child(agent: String) =
        AgentTrace(traceId = traceId, agent = agent, runId = newRunId(), parentAgent = this.agent, parentRunId = runId)

    override fun toString() = "$agent run $runId of $traceId" + (parentRunId?.let { ", started by $parentAgent run $it" } ?: "")

    companion object {
        const val INBOX_SYNC = "inbox-sync"
        const val INBOX_CLASSIFIER = "inbox-classifier"
        const val ASSIGNMENT_AGENT = "assignment-agent"
        const val BROWSER_AGENT = "browser-agent"

        /** The root of the runs for the email with [messageId]: the sync that handles it. */
        fun forEmail(messageId: MessageId) = AgentTrace(traceId = "email:${messageId.value}", agent = INBOX_SYNC, runId = newRunId())

        private fun newRunId() = UUID.randomUUID().toString()
    }
}
