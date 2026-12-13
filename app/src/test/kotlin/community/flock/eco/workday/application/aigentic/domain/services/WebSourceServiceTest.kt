package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.AgentTrace
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WebSourceServiceTest {
    private val browsed = mutableListOf<Pair<String, String>>()
    private val traces = mutableListOf<AgentTrace>()
    private val service =
        WebSourceService(
            browserService(agent = { url, goal, _, trace ->
                "details of $url".also {
                    browsed += url to goal
                    traces += trace
                }
            }),
        )

    @Test
    fun `has the browser agent read a link for the details of the job`() {
        val link = "https://stedin-vms.my.site.com/vms/a1JQt00000Ft3uHMAR"

        assertTrue(service.reader().read(link, assignmentRun).startsWith("details of $link"))
        assertEquals(listOf(link to WebSourceService.GOAL), browsed)
    }

    @Test
    fun `keeps the pages the browser agent kept, and tells the agent`() {
        val link = "https://stedin-vms.my.site.com/vms/a1JQt00000Ft3uHMAR"
        val reader =
            WebSourceService(
                browserService(
                    browser = FakeBrowser(mapOf(link to page(link, text = "Support Analist\nDe volledige omschrijving"))),
                    agent = { url, _, tools, _ ->
                        tools.open(url)
                        tools.keepPage(null, null)
                        "Support Analist, 36 uur"
                    },
                ),
            ).reader()

        val answer = reader.read(link, assignmentRun)

        assertTrue(answer.startsWith("Support Analist, 36 uur"))
        assertTrue(answer.contains("full text of $link (41 characters) was kept"))
        assertEquals(listOf("Support Analist\nDe volledige omschrijving"), reader.keptPages.map { it.text })
    }

    @Test
    fun `the browser agent runs as a child of the agent that asks, and its answer names the run`() {
        val answer = service.reader().read("https://www.stedin.net/werken-bij", assignmentRun)

        val run = traces.single()
        assertEquals(AgentTrace.BROWSER_AGENT, run.agent)
        assertEquals("email:a", run.traceId)
        assertEquals(AgentTrace.ASSIGNMENT_AGENT, run.parentAgent)
        assertEquals("assignment-run", run.parentRunId)
        assertTrue(answer.endsWith("(Read by browser-agent run ${run.runId})"))
    }

    @Test
    fun `only opens https links to public hosts`() {
        val reader = service.reader()
        listOf(
            "http://www.stedin.net",
            "https://169.254.169.254/computeMetadata/v1/",
            "https://metadata.google.internal/computeMetadata/v1/",
            "https://localhost/admin",
            "https://workday-app-abc.a.run.app/api",
            "https://user:pw@www.stedin.net",
            "https://www.stedin.net:8443",
            "file:///etc/passwd",
            "not a link",
        ).forEach { assertTrue(reader.read(it, assignmentRun).startsWith("Not read"), it) }
        assertEquals(emptyList<Pair<String, String>>(), browsed)
    }

    @Test
    fun `opens at most a few links for one email`() {
        val reader = service.reader()
        repeat(WebSourceService.MAX_READS) { reader.read("https://www.stedin.net/$it", assignmentRun) }

        assertTrue(reader.read("https://www.stedin.net/more", assignmentRun).startsWith("Not read"))
        assertEquals(WebSourceService.MAX_READS, browsed.size)
        assertTrue(service.reader().read("https://www.stedin.net/more", assignmentRun).startsWith("details of https://www.stedin.net/more"))
    }
}
