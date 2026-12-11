package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import community.flock.aigentic.core.annotations.AigenticParameter
import community.flock.eco.workday.application.aigentic.domain.model.IncomingEmail

@AigenticParameter
data class EmailToClassify(
    val from: String,
    val subject: String,
    val body: String,
    val attachmentNames: List<String>,
)

fun IncomingEmail.toEmailToClassify() =
    EmailToClassify(
        from = from,
        subject = subject,
        body = body,
        attachmentNames = attachmentNames,
    )
