package community.flock.eco.workday.application.mcp.adapters.inbound.mcp

import community.flock.eco.workday.application.config.properties.McpProperties
import jakarta.servlet.http.HttpServletRequest
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/**
 * The MCP server as an OAuth protected resource (RFC 9728): it tells an MCP client, such as
 * Claude, at which authorization server its user logs in. That is Hydra, whose access tokens
 * the API accepts already.
 */
@RestController
class McpResource(
    private val properties: McpProperties,
    @Value("\${spring.security.oauth2.resourceserver.jwt.issuer-uri:}") private val issuer: String,
) {
    @GetMapping(METADATA_PATH, "$METADATA_PATH$ENDPOINT")
    fun metadata(request: HttpServletRequest): ResponseEntity<Map<String, Any>> =
        if (issuer.isBlank()) {
            ResponseEntity.notFound().build()
        } else {
            ResponseEntity.ok(
                mapOf(
                    "resource" to "${baseUrl(request)}$ENDPOINT",
                    "resource_name" to "Flock Workday",
                    "authorization_servers" to listOf(issuer),
                    "scopes_supported" to properties.scopes,
                    "bearer_methods_supported" to listOf("header"),
                ),
            )
        }

    /** Where the metadata is; null when there is no authorization server to log in at, only API keys. */
    fun metadataUrl(request: HttpServletRequest): String? = if (issuer.isBlank()) null else "${baseUrl(request)}$METADATA_PATH$ENDPOINT"

    private fun baseUrl(request: HttpServletRequest): String =
        properties.publicUrl.trimEnd('/').ifBlank {
            request.requestURL.removeSuffix(request.requestURI).toString()
        }

    companion object {
        const val ENDPOINT = "/mcp"
        const val METADATA_PATH = "/.well-known/oauth-protected-resource"
    }
}
