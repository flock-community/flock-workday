package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import community.flock.aigentic.core.agent.AgentRun
import community.flock.aigentic.core.annotations.AigenticParameter
import community.flock.aigentic.core.annotations.Description
import community.flock.eco.workday.application.aigentic.domain.model.AgentTrace
import org.slf4j.LoggerFactory

/**
 * The trace of a run in the input of the agent, so that it is part of the run on the aigentic platform:
 * the runs of one email refer to each other by it, and can be shown as a tree.
 */
@AigenticParameter
data class RunTrace(
    @Description("The email the runs are for, such as email:<message id>")
    val traceId: String,
    @Description("The agent of this run")
    val agent: String,
    @Description("The id of this run")
    val runId: String,
    @Description("The agent that started this run")
    val parentAgent: String? = null,
    @Description("The id of the run that started this run")
    val parentRunId: String? = null,
)

/** The description of the trace field in the input of an agent. */
const val TRACE_DESCRIPTION = "Only to trace the runs of the agents, which refer to each other by it: ignore it for your task"

fun AgentTrace.toRunTrace() =
    RunTrace(traceId = traceId, agent = agent, runId = runId, parentAgent = parentAgent, parentRunId = parentRunId)

private val traceLogger = LoggerFactory.getLogger(RunTrace::class.java)

/** Logs which run on the aigentic platform the run with [trace] is, so that a trace can be found there. */
fun AgentRun<*>.logPublished(trace: AgentTrace) {
    traceLogger.info("$trace: platform run ${platformRunId?.value ?: "(not published)"}")
}
