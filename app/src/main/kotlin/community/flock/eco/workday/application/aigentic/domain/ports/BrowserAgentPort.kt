package community.flock.eco.workday.application.aigentic.domain.ports

import community.flock.eco.workday.application.aigentic.domain.model.AgentTrace
import community.flock.eco.workday.application.aigentic.domain.model.BrowserTools

/** The browser agent: browses from [url] with [tools] until it has what [goal] asks, in a run with [trace], and tells what it found. */
fun interface BrowserAgentPort {
    fun browse(
        url: String,
        goal: String,
        tools: BrowserTools,
        trace: AgentTrace,
    ): String
}
