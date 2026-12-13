package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import community.flock.aigentic.core.annotations.AigenticParameter
import community.flock.aigentic.core.annotations.Description

@AigenticParameter
data class BrowseTask(
    @Description("The link to start from; you can only open pages of its website")
    val url: String,
    @Description("What to find")
    val goal: String,
    @Description(TRACE_DESCRIPTION)
    val trace: RunTrace,
)

@AigenticParameter
data class BrowseResult(
    @Description("What you found for the goal, copied as completely as the pages have it, in their language; and what you could not find")
    val content: String,
)

@AigenticParameter
data class PageToOpen(
    @Description("The https address of a page of the website of the link")
    val url: String,
)

@AigenticParameter
data class ElementToClick(
    @Description("The number of the element on the page")
    val element: Int,
)

@AigenticParameter
data class TextToType(
    @Description("The number of the text field on the page")
    val element: Int,
    val text: String,
)

@AigenticParameter
data class LogInOnPage(
    @Description("Why you log in, such as: the page asks to log in")
    val reason: String,
)

@AigenticParameter
data class PartToKeep(
    @Description("The first words of the part of the page to keep, exactly as on the page; leave out to keep from the start")
    val from: String? = null,
    @Description("The last words of the part of the page to keep, exactly as on the page; leave out to keep to the end")
    val to: String? = null,
)

@AigenticParameter
data class PageView(
    @Description("The page: its address, its text and the elements you can click or type in, or why the action was not done")
    val page: String,
)
