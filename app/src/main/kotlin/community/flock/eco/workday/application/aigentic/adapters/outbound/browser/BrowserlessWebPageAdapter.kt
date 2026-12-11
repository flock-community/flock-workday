package community.flock.eco.workday.application.aigentic.adapters.outbound.browser

import community.flock.eco.workday.application.aigentic.domain.model.WebReadException
import community.flock.eco.workday.application.aigentic.domain.ports.WebPagePort
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

class BrowserlessWebPageAdapter(
    private val browser: BrowserlessClient,
) : WebPagePort {
    override fun read(url: String): String {
        val page = browser.run("read-page.mjs", buildJsonObject { put("url", url) })
        val status = page["status"]?.jsonPrimitive?.int ?: 0
        if (status >= 400) throw WebReadException("The website answered $status")
        val title = page["title"]?.jsonPrimitive?.content.orEmpty()
        return "$title\n\n${page["text"]?.jsonPrimitive?.content.orEmpty()}".trim()
    }
}
