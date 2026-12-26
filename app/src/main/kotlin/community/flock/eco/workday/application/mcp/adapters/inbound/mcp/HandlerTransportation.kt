package community.flock.eco.workday.application.mcp.adapters.inbound.mcp

import com.fasterxml.jackson.databind.ObjectMapper
import community.flock.eco.workday.api.McpHandlers
import community.flock.wirespec.kotlin.Wirespec
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationContext
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.AccessDeniedException
import org.springframework.stereotype.Component
import org.springframework.web.method.ControllerAdviceBean
import org.springframework.web.method.annotation.ExceptionHandlerMethodResolver
import org.springframework.web.server.ResponseStatusException

/**
 * Lets a tool call the controller of its endpoint: the bean itself, in the request and with the login of
 * the MCP client, so its authority checks and its transactions apply. An exception gets the answer it
 * has on the website, from the same advices.
 */
@Component
class HandlerTransportation(
    handlers: List<Wirespec.Handler>,
    serialization: Wirespec.Serialization,
    context: ApplicationContext,
    private val objectMapper: ObjectMapper,
) : Wirespec.Transportation {
    private val controllers = McpHandlers(handlers, serialization)
    private val advices =
        ControllerAdviceBean
            .findAnnotatedBeans(context)
            .mapNotNull { advice -> advice.beanType?.let { advice to ExceptionHandlerMethodResolver(it) } }
            .filter { (_, methods) -> methods.hasExceptionMappings() }

    override suspend fun transport(request: Wirespec.RawRequest): Wirespec.RawResponse =
        try {
            controllers.transport(request)
        } catch (e: Exception) {
            answerTo(e) ?: run {
                // What went wrong inside is for the log, not for the client
                log.error("{} /{} failed", request.method, request.path.joinToString("/"), e)
                throw e
            }
        }

    private fun answerTo(e: Exception): Wirespec.RawResponse? =
        when (e) {
            is AccessDeniedException -> ResponseEntity.status(HttpStatus.FORBIDDEN).build<Any>()
            is ResponseStatusException -> ResponseEntity.status(e.statusCode).body(e.reason)
            else -> adviceOn(e)
        }?.toRawResponse()

    private fun adviceOn(e: Exception): ResponseEntity<*>? =
        advices.firstNotNullOfOrNull { (advice, methods) ->
            methods.resolveMethodByThrowable(e)?.let { method ->
                val cause = generateSequence<Throwable>(e) { it.cause }.first(method.parameterTypes.single()::isInstance)
                method.invoke(advice.resolveBean(), cause) as? ResponseEntity<*>
            }
        }

    private fun ResponseEntity<*>.toRawResponse() =
        Wirespec.RawResponse(
            statusCode = statusCode.value(),
            headers = emptyMap(),
            body = body?.let { (it as? String)?.toByteArray() ?: objectMapper.writeValueAsBytes(it) },
        )

    private companion object {
        private val log = LoggerFactory.getLogger(HandlerTransportation::class.java)
    }
}
