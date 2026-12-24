package community.flock.eco.workday.application.mcp.adapters.outbound.http

import community.flock.eco.workday.application.common.domain.model.McpCall
import community.flock.eco.workday.application.mcp.domain.model.ApiCall
import community.flock.eco.workday.application.mcp.domain.model.ApiPayload
import community.flock.eco.workday.application.mcp.domain.model.ApiResult
import community.flock.eco.workday.application.mcp.domain.ports.ApiClientPort
import org.springframework.core.env.Environment
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.http.client.JdkClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.RestClient
import org.springframework.web.util.UriUtils
import java.net.URI
import java.net.http.HttpClient
import java.time.Duration

/**
 * Calls the API of this application over HTTP on its own port. The call goes through the same
 * security, (de)serialization and error handling as one from outside, with the credentials of
 * the caller.
 */
@Component
class LocalApiClientAdapter(
    private val environment: Environment,
    restClientBuilder: RestClient.Builder,
) : ApiClientPort {
    private val restClient =
        restClientBuilder
            .requestFactory(
                JdkClientHttpRequestFactory(
                    HttpClient
                        .newBuilder()
                        .version(HttpClient.Version.HTTP_1_1)
                        // A redirect is the login page: an answer, not something to follow
                        .followRedirects(HttpClient.Redirect.NEVER)
                        .connectTimeout(Duration.ofSeconds(2))
                        .build(),
                ).apply { setReadTimeout(Duration.ofSeconds(60)) },
            ).build()

    override fun execute(call: ApiCall): ApiResult {
        val request =
            restClient
                .method(HttpMethod.valueOf(call.method))
                .uri(call.uri())
                .headers { headers -> call.headers.forEach { (name, values) -> headers.addAll(name, values) } }
                .header(HttpHeaders.AUTHORIZATION, call.authorization)
                .header(McpCall.HEADER, McpCall.mark)
                .accept(MediaType.APPLICATION_JSON, MediaType.ALL)
        when (val payload = call.payload) {
            is ApiPayload.Json -> request.contentType(MediaType.APPLICATION_JSON).body(payload.value)
            is ApiPayload.File -> request.contentType(MediaType.MULTIPART_FORM_DATA).body(payload.toMultipart())
            null -> Unit
        }
        return request.exchange { _, response ->
            ApiResult(
                status = response.statusCode.value(),
                contentType = response.headers.contentType?.let { "${it.type}/${it.subtype}".lowercase() },
                total = response.headers.getFirst("x-total"),
                body = response.body.readAllBytes(),
            )
        }!!
    }

    // Everything but the unreserved characters is encoded, so a value stays one segment or parameter
    private fun ApiCall.uri(): URI {
        val path = pathVariables.entries.fold(path) { path, (name, value) -> path.replace("{$name}", value.encoded()) }
        val query = queries.flatMap { (name, values) -> values.map { "${name.encoded()}=${it.encoded()}" } }.joinToString("&")
        // The port the server listens on, which is only known once it runs
        val port = environment.getRequiredProperty("local.server.port")
        return URI.create("http://localhost:$port$path" + if (query.isEmpty()) "" else "?$query")
    }

    private fun String.encoded() = UriUtils.encode(this, Charsets.UTF_8)

    private fun ApiPayload.File.toMultipart() =
        LinkedMultiValueMap<String, Any>().apply {
            add(
                field,
                object : ByteArrayResource(content) {
                    override fun getFilename() = name
                },
            )
        }
}
