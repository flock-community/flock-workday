package community.flock.eco.workday.application.mcp.adapters.inbound.mcp

import com.fasterxml.jackson.databind.json.JsonMapper
import community.flock.eco.workday.application.mcp.domain.model.ApiBody
import community.flock.eco.workday.application.mcp.domain.model.ApiOperation
import community.flock.eco.workday.application.mcp.domain.model.ApiResult
import community.flock.eco.workday.application.mcp.domain.model.InvalidToolArgumentsException
import community.flock.eco.workday.application.mcp.domain.services.ApiToolService
import io.modelcontextprotocol.common.McpTransportContext
import io.modelcontextprotocol.json.jackson2.JacksonMcpJsonMapper
import io.modelcontextprotocol.server.McpServer
import io.modelcontextprotocol.server.McpStatelessServerFeatures.SyncToolSpecification
import io.modelcontextprotocol.server.transport.HttpServletStatelessServerTransport
import io.modelcontextprotocol.spec.McpSchema
import org.slf4j.LoggerFactory
import org.springframework.boot.web.servlet.ServletRegistrationBean
import org.springframework.http.HttpHeaders
import org.springframework.stereotype.Component
import java.util.Base64

/**
 * The MCP server at `/mcp`, with a tool for every endpoint of the API. It is stateless: every
 * request brings its own credentials, so it works with any number of instances. The security
 * configuration only lets requests with a valid access token of flock-auth through.
 */
@Component
class McpServlet(
    private val apiToolService: ApiToolService,
) : ServletRegistrationBean<HttpServletStatelessServerTransport>() {
    init {
        // Of its own: the JSON of the protocol does not follow the settings of the API
        val jsonMapper = JacksonMcpJsonMapper(JsonMapper.builder().build())
        val transport =
            HttpServletStatelessServerTransport
                .builder()
                .jsonMapper(jsonMapper)
                .messageEndpoint(McpResource.ENDPOINT)
                .maxRequestSize(MAX_REQUEST_SIZE)
                .contextExtractor { request ->
                    McpTransportContext.create(mapOf(AUTHORIZATION to request.getHeader(HttpHeaders.AUTHORIZATION).orEmpty()))
                }.build()
        McpServer
            .sync(transport)
            .jsonMapper(jsonMapper)
            .serverInfo("flock-workday", "1.0.0")
            .instructions(INSTRUCTIONS)
            .capabilities(
                McpSchema.ServerCapabilities
                    .builder()
                    .tools(false)
                    .build(),
            ).tools(apiToolService.operations.map { it.toTool() })
            .immediateExecution(true)
            .build()
        servlet = transport
        setName("mcp")
        addUrlMappings(McpResource.ENDPOINT)
    }

    private fun ApiOperation.toTool(): SyncToolSpecification {
        val tool =
            McpSchema.Tool
                .builder(name, apiToolService.inputSchema(this))
                .title(title())
                .description(description())
                .annotations(
                    McpSchema.ToolAnnotations
                        .builder()
                        .title(title())
                        .readOnlyHint(isReadOnly)
                        // Everything but adding something changes or deletes what is there
                        .destructiveHint(method == "PUT" || method == "DELETE")
                        .idempotentHint(method != "POST")
                        .openWorldHint(false)
                        .build(),
                ).build()
        return SyncToolSpecification(tool) { context, request -> call(this, context, request) }
    }

    private fun call(
        operation: ApiOperation,
        context: McpTransportContext,
        request: McpSchema.CallToolRequest,
    ): McpSchema.CallToolResult =
        try {
            apiToolService
                .call(operation, request.arguments().orEmpty(), context.get(AUTHORIZATION) as String)
                .toToolResult(operation)
        } catch (e: InvalidToolArgumentsException) {
            toolResult(isError = true, text(e.message.orEmpty()))
        } catch (e: Exception) {
            // What went wrong inside is for the log, not for the client
            log.error("Tool {} failed", operation.name, e)
            toolResult(isError = true, text("The call failed, it may or may not have been carried out"))
        }

    private fun ApiResult.toToolResult(operation: ApiOperation): McpSchema.CallToolResult =
        when {
            isError -> toolResult(isError = true, text("HTTP $status ${body.decodeToString()}".trim()))
            body.isEmpty() -> toolResult(isError = false, text("Done (HTTP $status)"))
            else ->
                toolResult(
                    isError = false,
                    *listOfNotNull(content(operation), total?.let { text("Total number of items over all pages: $it") }).toTypedArray(),
                )
        }

    private fun ApiResult.content(operation: ApiOperation): McpSchema.Content {
        val type = contentType ?: "application/octet-stream"
        return when {
            type.startsWith("text/") || type.endsWith("json") || type.endsWith("xml") && !type.contains("openxml") ->
                text(body.decodeToString())
            type in IMAGE_TYPES -> McpSchema.ImageContent.builder(base64(), type).build()
            else ->
                McpSchema.EmbeddedResource
                    .builder(
                        McpSchema.BlobResourceContents
                            .builder("workday://${operation.name}", base64())
                            .mimeType(type)
                            .build(),
                    ).build()
        }
    }

    private fun ApiResult.base64() = Base64.getEncoder().encodeToString(body)

    private fun text(text: String) = McpSchema.TextContent.builder(text).build()

    private fun toolResult(
        isError: Boolean,
        vararg content: McpSchema.Content,
    ) = McpSchema.CallToolResult
        .builder()
        .content(content.toList())
        .isError(isError)
        .build()

    /** `GetJobByCode` as `Get job by code`. */
    private fun ApiOperation.title() =
        name
            .replace(WORD_START, " ")
            .lowercase()
            .replaceFirstChar { it.uppercase() }

    private fun ApiOperation.description() =
        listOfNotNull(
            "${title()} ($method $path).",
            responseType?.let { "Returns $it." },
            "Uploads a file.".takeIf { body is ApiBody.File },
        ).joinToString(" ")

    companion object {
        private val log = LoggerFactory.getLogger(McpServlet::class.java)
        private const val AUTHORIZATION = "authorization"

        // A file of 10 MB, the most the API takes, in base64
        private const val MAX_REQUEST_SIZE = 14 * 1024 * 1024
        private val WORD_START = Regex("(?<=[a-z])(?=[A-Z])")
        private val IMAGE_TYPES = setOf("image/png", "image/jpeg", "image/gif", "image/webp")
        private val INSTRUCTIONS =
            """
            Flock Workday: people, contracts, assignments, clients, projects, work days, leave days, sick days,
            unassigned days, events, expenses, CVs, jobs, laptops, todos and reports. There is a tool for every endpoint of its API.

            - The tools act as the signed-in user and are limited to what that user may see and do. HTTP 403 means
              the user lacks the authority; do not try to work around it.
            - Start with GetPersonMe for the person of the user. A personId is the uuid of a person.
              GetWorkDayAll and GetLeaveDayAll need one, and GetCvClientExperiences needs a client.
            - Most items are identified by their code (or uuid or id), not by the numeric id.
            - Lists are paged: page starts at 0, and size is 20 when left out. The total is given with the list.
              Sort with a field and a direction, such as "from,desc".
            - Dates are ISO 8601 (2024-12-31). In days, hours are given per day from `from` up to and including `to`.
            - A PUT replaces the whole item: get it first, and send back every field that should stay.
            - GetAuditAll tells who changed what, newest first; GetAuditById gives the full item before and after.
            """.trimIndent()
    }
}
