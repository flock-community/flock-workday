package community.flock.eco.workday.application.mcp.domain.model

/** A call of an endpoint, with the credentials of the one who makes it. */
class ApiCall(
    val method: String,
    /** The path with the placeholders of [pathVariables] in it, such as `/api/jobs/{code}`. */
    val path: String,
    val pathVariables: Map<String, String>,
    val queries: Map<String, List<String>>,
    val headers: Map<String, List<String>>,
    val payload: ApiPayload?,
    /** The value of the `Authorization` header. */
    val authorization: String,
)

sealed interface ApiPayload {
    class Json(
        val value: Any,
    ) : ApiPayload

    class File(
        val field: String,
        val name: String,
        val content: ByteArray,
    ) : ApiPayload
}

class ApiResult(
    val status: Int,
    /** The media type without parameters, in lower case. */
    val contentType: String?,
    /** The number of elements of all pages, for a paged list. */
    val total: String?,
    val body: ByteArray,
) {
    val isError: Boolean get() = status !in 200..299
}
