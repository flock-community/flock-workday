package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import community.flock.aigentic.core.annotations.AigenticParameter
import community.flock.aigentic.core.annotations.Description
import community.flock.eco.workday.application.aigentic.domain.model.AgentTrace
import community.flock.eco.workday.application.aigentic.domain.model.AigenticClient
import community.flock.eco.workday.application.aigentic.domain.model.IncomingEmail
import java.time.ZoneId

@AigenticParameter
data class AssignmentEmail(
    val from: String,
    val subject: String,
    @Description("The day the email arrived, as yyyy-MM-dd, to work out dates such as 'next month' or 'per 1 februari'")
    val receivedOn: String,
    val body: String,
    val attachmentNames: List<String>,
    @Description("The clients Flock knows; the email can be from one of them or from an intermediary on behalf of one of them")
    val clients: List<KnownClient>,
    @Description(TRACE_DESCRIPTION)
    val trace: RunTrace,
)

@AigenticParameter
data class KnownClient(
    val code: String,
    val name: String,
)

fun IncomingEmail.toAssignmentEmail(
    clients: List<AigenticClient>,
    trace: AgentTrace,
) = AssignmentEmail(
    from = from,
    subject = subject,
    receivedOn = receivedAt.atZone(ZoneId.of("Europe/Amsterdam")).toLocalDate().toString(),
    body = body,
    attachmentNames = attachmentNames,
    clients = clients.map { KnownClient(code = it.code, name = it.name) },
    trace = trace.toRunTrace(),
)
