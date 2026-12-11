package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import community.flock.aigentic.core.annotations.AigenticParameter
import community.flock.aigentic.core.annotations.Description
import community.flock.eco.workday.application.aigentic.domain.model.StedinRequest

@AigenticParameter
data class StedinRequestPage(
    val url: String,
    @Description("The text of the request page in the Stedin VMS")
    val page: String,
)

@AigenticParameter
data class StedinRequestDetails(
    @Description("The request number, such as SRQ177960")
    val requestNumber: String? = null,
    @Description("The job title (functiebenaming)")
    val title: String? = null,
    @Description("The description of the work: the context, the tasks, the requirements and the wishes, as complete as the page has it")
    val description: String? = null,
    @Description("When the work starts, as yyyy-MM-dd")
    val startDate: String? = null,
    @Description("When the work ends, as yyyy-MM-dd")
    val endDate: String? = null,
    @Description("The hours per week")
    val hoursPerWeek: Double? = null,
    @Description("The maximum hourly rate in euro")
    val maxRate: Double? = null,
    @Description("Where the work is")
    val location: String? = null,
    @Description("Until when candidates can be offered, as yyyy-MM-dd")
    val offerDeadline: String? = null,
)

fun StedinRequestDetails.toStedinRequest(url: String) =
    StedinRequest(
        url = url,
        requestNumber = requestNumber,
        title = title,
        description = description,
        startDate = startDate.toLocalDateOrNull(),
        endDate = endDate.toLocalDateOrNull(),
        hoursPerWeek = hoursPerWeek,
        maxRate = maxRate,
        location = location,
        offerDeadline = offerDeadline.toLocalDateOrNull(),
    )
