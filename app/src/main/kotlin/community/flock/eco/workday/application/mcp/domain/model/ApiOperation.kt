package community.flock.eco.workday.application.mcp.domain.model

/** A JSON Schema, as a tree of maps, lists and values. */
typealias JsonSchema = Map<String, Any>

/** An endpoint of the API, as its contract describes it. */
data class ApiOperation(
    val name: String,
    val method: String,
    val path: String,
    val parameters: List<ApiParameter>,
    val body: ApiBody?,
    /** What a successful call gives, such as `Job` or `Job[]`; null when it has no body. */
    val responseType: String?,
) {
    val isReadOnly: Boolean get() = method == "GET"
}

data class ApiParameter(
    val name: String,
    val location: ApiParameterLocation,
    val required: Boolean,
    val schema: JsonSchema,
)

enum class ApiParameterLocation { PATH, QUERY, HEADER }

sealed interface ApiBody {
    data class Json(
        val schema: JsonSchema,
        val required: Boolean,
    ) : ApiBody

    /** A file, sent as the multipart field [field]. */
    data class File(
        val field: String,
    ) : ApiBody
}
