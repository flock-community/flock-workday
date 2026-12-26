package community.flock.eco.workday.application.mcp.adapters.inbound.mcp

import community.flock.eco.workday.api.McpTools
import io.modelcontextprotocol.server.transport.HttpServletStatelessServerTransport
import org.springframework.boot.web.servlet.ServletRegistrationBean
import org.springframework.stereotype.Component

/**
 * The MCP server at `/mcp`, with a tool for every endpoint of the API. It is stateless: every
 * request brings its own credentials, so it works with any number of instances. The security
 * configuration only lets requests with a valid access token of flock-auth through.
 */
@Component
class McpServlet(
    controllers: HandlerTransportation,
) : ServletRegistrationBean<HttpServletStatelessServerTransport>() {
    init {
        val transport =
            HttpServletStatelessServerTransport
                .builder()
                .messageEndpoint(McpResource.ENDPOINT)
                .maxRequestSize(MAX_REQUEST_SIZE)
                .build()
        McpTools(controllers) { emptyMap() }.server(transport)
        servlet = transport
        setName("mcp")
        addUrlMappings(McpResource.ENDPOINT)
    }

    companion object {
        // A file of 10 MB, the most the API takes, in base64
        private const val MAX_REQUEST_SIZE = 14 * 1024 * 1024
    }
}
