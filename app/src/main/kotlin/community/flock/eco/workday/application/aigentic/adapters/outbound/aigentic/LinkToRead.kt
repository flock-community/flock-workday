package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import community.flock.aigentic.core.annotations.AigenticParameter
import community.flock.aigentic.core.annotations.Description

@AigenticParameter
data class LinkToRead(
    @Description("The https link from the email to open")
    val url: String,
)

@AigenticParameter
data class LinkContent(
    val url: String,
    @Description("What the page says, or why it could not be read, and whether its full text was kept for the description")
    val content: String,
)
