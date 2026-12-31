package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import community.flock.aigentic.core.annotations.AigenticParameter
import community.flock.aigentic.core.annotations.Description
import community.flock.eco.workday.application.aigentic.domain.model.EmailJob

@AigenticParameter
data class ExtractedJob(
    @Description("false when the email asks for no concrete work, such as a general question or a reply in an ongoing conversation")
    val asksForWork: Boolean,
    @Description("A short title of the role or work, such as 'Senior Kotlin developer'")
    val title: String,
    @Description(
        "What the work is: the client's context, the tasks, the skills asked for, the hours per week, the location and who sent the request",
    )
    val description: String,
    @Description("When the work starts, as yyyy-MM-dd; leave out when the email does not say")
    val startDate: String? = null,
    @Description("When the work ends, as yyyy-MM-dd; leave out when the email does not say")
    val endDate: String? = null,
    @Description("The lowest hourly rate in euro, the same as rateMax for one fixed rate; leave out when the email does not say")
    val rateMin: Double? = null,
    @Description("The highest hourly rate in euro, the same as rateMin for one fixed rate; leave out when the email does not say")
    val rateMax: Double? = null,
    @Description("The code of the known client that asks for the work; leave out when it is none of them")
    val clientCode: String? = null,
    @Description(
        "The reference number the client or intermediary gives the request, such as 'SRQ177963' (aanvraagnummer) in a Stedin " +
            "email; leave out when the email and the pages do not give one",
    )
    val reference: String? = null,
    @Description(
        "The deadline to offer candidates, in Dutch time: as yyyy-MM-ddTHH:mm when a time is given, else as yyyy-MM-dd; " +
            "leave out when the email and the pages give no deadline, which is often the case",
    )
    val deadline: String? = null,
)

fun ExtractedJob.toEmailJob(): EmailJob? =
    if (!asksForWork) {
        null
    } else {
        EmailJob(
            title = title,
            description = description,
            startDate = startDate.toLocalDateOrNull(),
            endDate = endDate.toLocalDateOrNull(),
            rateMin = rateMin,
            rateMax = rateMax,
            clientCode = clientCode,
            reference = reference,
            deadline = deadline.toDeadlineOrNull(),
        )
    }
