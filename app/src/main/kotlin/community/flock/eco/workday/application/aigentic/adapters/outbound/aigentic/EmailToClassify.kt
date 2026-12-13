package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import community.flock.aigentic.core.annotations.AigenticParameter
import community.flock.aigentic.core.annotations.Description
import community.flock.eco.workday.application.aigentic.domain.model.AgentTrace
import community.flock.eco.workday.application.aigentic.domain.model.IncomingEmail

@AigenticParameter
data class EmailToClassify(
    val from: String,
    val subject: String,
    val body: String,
    val attachmentNames: List<String>,
    @Description(TRACE_DESCRIPTION)
    val trace: RunTrace,
)

fun IncomingEmail.toEmailToClassify(trace: AgentTrace) =
    EmailToClassify(
        from = from,
        subject = subject,
        body = body,
        attachmentNames = attachmentNames,
        trace = trace.toRunTrace(),
    )
