package community.flock.eco.workday.application.aigentic.domain.model

import java.time.LocalDate

/**
 * A request for a temporary worker in the Stedin VMS, as the Stedin agent read it: what the
 * email from the Stedin Inleendesk does not say, such as the dates, the hours and the rate.
 * What the request page does not say is null.
 */
data class StedinRequest(
    val url: String,
    val requestNumber: String?,
    val title: String?,
    val description: String?,
    val startDate: LocalDate?,
    val endDate: LocalDate?,
    val hoursPerWeek: Double?,
    val maxRate: Double?,
    val location: String?,
    val offerDeadline: LocalDate?,
) {
    /** The request as text, for the assignment agent that reads it as the page behind the link. */
    fun toText(): String =
        listOfNotNull(
            "Stedin request ${requestNumber.orEmpty()} at $url".trim(),
            title?.let { "Title: $it" },
            startDate?.let { "Start date: $it" },
            endDate?.let { "End date: $it" },
            hoursPerWeek?.let { "Hours per week: $it" },
            maxRate?.let { "Maximum hourly rate in euro: $it" },
            location?.let { "Location: $it" },
            offerDeadline?.let { "Offer candidates before: $it" },
            description?.let { "Description:\n$it" },
        ).joinToString("\n")
}
