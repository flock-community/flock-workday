package community.flock.eco.workday.application.mcp.adapters.outbound.openapi

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.convertValue
import community.flock.eco.workday.application.mcp.domain.model.ApiBody
import community.flock.eco.workday.application.mcp.domain.model.ApiOperation
import community.flock.eco.workday.application.mcp.domain.model.ApiParameter
import community.flock.eco.workday.application.mcp.domain.model.ApiParameterLocation
import community.flock.eco.workday.application.mcp.domain.model.JsonSchema
import community.flock.eco.workday.application.mcp.domain.ports.ApiContractPort
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component

/**
 * Reads the endpoints from the wirespec contracts, which the build writes as OpenAPI to the
 * classpath (the `openapi` execution of the wirespec plugin in `app/pom.xml`).
 */
@Component
class OpenApiContractAdapter(
    private val objectMapper: ObjectMapper,
) : ApiContractPort {
    override fun findAllOperations(): List<ApiOperation> {
        val document = ClassPathResource(CONTRACT).inputStream.use(objectMapper::readTree)
        val schemas = document.at("/components/schemas")
        return document
            .path("paths")
            .properties()
            .flatMap { (path, item) ->
                item
                    .properties()
                    .filter { (method, _) -> method in METHODS }
                    .map { (method, operation) -> operation.toOperation(method.uppercase(), path, schemas) }
            }
    }

    private fun JsonNode.toOperation(
        method: String,
        path: String,
        schemas: JsonNode,
    ) = ApiOperation(
        name = path("operationId").asText(),
        method = method,
        path = path,
        parameters =
            path("parameters").map {
                ApiParameter(
                    name = it.path("name").asText(),
                    location = ApiParameterLocation.valueOf(it.path("in").asText().uppercase()),
                    required = it.path("required").asBoolean(),
                    schema = it.path("schema").toSchema(schemas),
                )
            },
        body = get("requestBody")?.toBody(schemas),
        responseType =
            path("responses")
                .properties()
                .firstOrNull { (status, _) -> status.startsWith("2") }
                ?.value
                ?.at(JSON_SCHEMA)
                ?.typeName(),
    )

    private fun JsonNode.toBody(schemas: JsonNode): ApiBody {
        val schema = at(JSON_SCHEMA)
        val fileField =
            schema
                .dereference(schemas)
                .path("properties")
                .properties()
                .firstOrNull { (_, property) -> property.path("format").asText() == "binary" }
                ?.key
        return when (fileField) {
            null -> ApiBody.Json(schema = schema.toSchema(schemas), required = path("required").asBoolean())
            else -> ApiBody.File(fileField)
        }
    }

    /** The schema with the types it refers to written out, as a tool has no place to share them. */
    private fun JsonNode.toSchema(
        schemas: JsonNode,
        parents: Set<String> = emptySet(),
    ): JsonSchema {
        val reference = get(REF)?.asText()
        // A type that holds itself is left open at the second level
        if (reference in parents) return emptyMap()
        val schema = dereference(schemas)
        val seen = parents + setOfNotNull(reference)
        return buildMap {
            schema.properties().forEach { (key, value) ->
                when (key) {
                    "properties" -> put(key, value.properties().associate { (name, type) -> name to type.toSchema(schemas, seen) })
                    "items", "additionalProperties" -> put(key, if (value.isObject) value.toSchema(schemas, seen) else value.asBoolean())
                    // OpenAPI only, not JSON Schema; the contracts state what is optional with `required`
                    "nullable" -> Unit
                    else -> put(key, objectMapper.convertValue<Any>(value))
                }
            }
            // The contracts leave the type out for an object
            if ("properties" in this) put("type", "object")
        }
    }

    private fun JsonNode.dereference(schemas: JsonNode): JsonNode = get(REF)?.let { schemas.path(it.typeOfReference()) } ?: this

    private fun JsonNode.typeName(): String? =
        when {
            has(REF) -> path(REF).typeOfReference()
            path("type").asText() == "array" -> path("items").typeName()?.let { "$it[]" }
            path("format").asText() == "binary" -> "file"
            else -> path("type").asText().ifBlank { null }
        }

    private fun JsonNode.typeOfReference() = asText().substringAfterLast('/')

    companion object {
        private const val CONTRACT = "openapi/OpenAPI.json"
        private const val JSON_SCHEMA = "/content/application~1json/schema"
        private const val REF = "\$ref"
        private val METHODS = setOf("get", "post", "put", "patch", "delete")
    }
}
