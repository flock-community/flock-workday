package community.flock.eco.workday.application.mcp.domain.services

import community.flock.eco.workday.application.mcp.domain.model.ApiBody
import community.flock.eco.workday.application.mcp.domain.model.ApiCall
import community.flock.eco.workday.application.mcp.domain.model.ApiOperation
import community.flock.eco.workday.application.mcp.domain.model.ApiParameter
import community.flock.eco.workday.application.mcp.domain.model.ApiParameterLocation
import community.flock.eco.workday.application.mcp.domain.model.ApiPayload
import community.flock.eco.workday.application.mcp.domain.model.ApiResult
import community.flock.eco.workday.application.mcp.domain.model.InvalidToolArgumentsException
import community.flock.eco.workday.application.mcp.domain.model.JsonSchema
import community.flock.eco.workday.application.mcp.domain.ports.ApiClientPort
import community.flock.eco.workday.application.mcp.domain.ports.ApiContractPort
import java.util.Base64

/**
 * The endpoints of the API as tools: one tool per endpoint, with the path and query parameters
 * as arguments next to the request body (`body`, or `file` for an upload). A tool calls its
 * endpoint with the credentials of the caller, so what someone may do is decided there and
 * nowhere else.
 */
class ApiToolService(
    contractPort: ApiContractPort,
    private val clientPort: ApiClientPort,
) {
    /**
     * The API for the users of the application; not logging in, or the tasks a scheduler starts.
     * What opens a secret of the password manager is left out, as a tool would put it in a conversation.
     */
    val operations: List<ApiOperation> =
        contractPort
            .findAllOperations()
            .filter { operation -> API_PATHS.any { operation.path.startsWith(it) } }
            .filter { it.path !in SECRET_PATHS }

    fun inputSchema(operation: ApiOperation): JsonSchema {
        val parameters = operation.parameters.associate { it.name to it.schema }
        val body =
            when (val body = operation.body) {
                is ApiBody.Json -> mapOf(BODY to body.schema)
                is ApiBody.File -> mapOf(FILE to FILE_SCHEMA)
                null -> emptyMap()
            }
        val required =
            operation.parameters.filter { it.required }.map { it.name } +
                when (val body = operation.body) {
                    is ApiBody.Json -> listOf(BODY).filter { body.required }
                    is ApiBody.File -> listOf(FILE)
                    null -> emptyList()
                }
        return mapOf(
            "type" to "object",
            "properties" to parameters + body,
            "required" to required,
            "additionalProperties" to false,
        )
    }

    fun call(
        operation: ApiOperation,
        arguments: Map<String, Any?>,
        authorization: String,
    ): ApiResult =
        clientPort.execute(
            ApiCall(
                method = operation.method,
                path = operation.path,
                pathVariables =
                    operation
                        .parametersIn(ApiParameterLocation.PATH)
                        .associate { it.name to it.pathValue(arguments) },
                queries = operation.valuesOf(ApiParameterLocation.QUERY, arguments),
                headers = operation.valuesOf(ApiParameterLocation.HEADER, arguments),
                payload = operation.body?.payload(arguments),
                authorization = authorization,
            ),
        )

    private fun ApiOperation.parametersIn(location: ApiParameterLocation) = parameters.filter { it.location == location }

    // A blank value would turn /api/jobs/{code} into another path
    private fun ApiParameter.pathValue(arguments: Map<String, Any?>): String =
        arguments[name]?.toString()?.takeIf { it.isNotBlank() }
            ?: throw InvalidToolArgumentsException("$name is required")

    private fun ApiOperation.valuesOf(
        location: ApiParameterLocation,
        arguments: Map<String, Any?>,
    ): Map<String, List<String>> = parametersIn(location).associate { it.name to it.values(arguments) }.filterValues { it.isNotEmpty() }

    private fun ApiParameter.values(arguments: Map<String, Any?>): List<String> =
        when (val value = arguments[name]) {
            null -> emptyList()
            is Collection<*> -> value.filterNotNull().map { it.toString() }
            else -> listOf(value.toString())
        }

    private fun ApiBody.payload(arguments: Map<String, Any?>): ApiPayload? =
        when (this) {
            is ApiBody.Json -> arguments[BODY]?.let { ApiPayload.Json(it) }
            is ApiBody.File -> {
                val file = arguments[FILE] as? Map<*, *> ?: throw InvalidToolArgumentsException("$FILE is required")
                ApiPayload.File(field = field, name = file.text(FILE_NAME), content = decode(file.text(FILE_CONTENT)))
            }
        }

    private fun Map<*, *>.text(key: String): String = get(key) as? String ?: throw InvalidToolArgumentsException("$FILE.$key is required")

    private fun decode(content: String): ByteArray =
        try {
            Base64.getMimeDecoder().decode(content)
        } catch (_: IllegalArgumentException) {
            throw InvalidToolArgumentsException("$FILE.$FILE_CONTENT is not valid base64")
        }

    companion object {
        private val API_PATHS = listOf("/api/", "/export/")
        private val SECRET_PATHS = setOf("/api/passwords/{code}/secret", "/api/passwords/{code}/otp")
        private const val BODY = "body"
        private const val FILE = "file"
        private const val FILE_NAME = "name"
        private const val FILE_CONTENT = "contentBase64"
        private val FILE_SCHEMA: JsonSchema =
            mapOf(
                "type" to "object",
                "properties" to
                    mapOf(
                        FILE_NAME to mapOf("type" to "string", "description" to "File name with its extension"),
                        FILE_CONTENT to mapOf("type" to "string", "description" to "The content of the file, base64 encoded"),
                    ),
                "required" to listOf(FILE_NAME, FILE_CONTENT),
            )
    }
}
