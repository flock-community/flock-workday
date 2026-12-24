package community.flock.eco.workday.application.mcp.domain.services

import community.flock.eco.workday.application.mcp.domain.model.ApiBody
import community.flock.eco.workday.application.mcp.domain.model.ApiCall
import community.flock.eco.workday.application.mcp.domain.model.ApiOperation
import community.flock.eco.workday.application.mcp.domain.model.ApiParameter
import community.flock.eco.workday.application.mcp.domain.model.ApiParameterLocation.PATH
import community.flock.eco.workday.application.mcp.domain.model.ApiParameterLocation.QUERY
import community.flock.eco.workday.application.mcp.domain.model.ApiPayload
import community.flock.eco.workday.application.mcp.domain.model.ApiResult
import community.flock.eco.workday.application.mcp.domain.model.InvalidToolArgumentsException
import community.flock.eco.workday.application.mcp.domain.ports.ApiClientPort
import community.flock.eco.workday.application.mcp.domain.ports.ApiContractPort
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ApiToolServiceTest {
    private val string = mapOf("type" to "string")

    private val update =
        ApiOperation(
            name = "PutThing",
            method = "PUT",
            path = "/api/things/{code}",
            parameters =
                listOf(
                    ApiParameter("code", PATH, true, string),
                    ApiParameter("sort", QUERY, false, mapOf("type" to "array", "items" to string)),
                    ApiParameter("size", QUERY, false, mapOf("type" to "integer")),
                ),
            body = ApiBody.Json(mapOf("type" to "object"), required = true),
            responseType = "Thing",
        )
    private val upload = ApiOperation("PostFile", "POST", "/api/files", emptyList(), ApiBody.File("file"), "string")
    private val secret = ApiOperation("GetPasswordSecret", "GET", "/api/passwords/{code}/secret", emptyList(), null, "PasswordSecret")
    private val otp = ApiOperation("GetPasswordOtp", "GET", "/api/passwords/{code}/otp", emptyList(), null, "PasswordOtp")
    private val task = ApiOperation("RunTask", "POST", "/tasks/run", emptyList(), null, null)

    private val calls = mutableListOf<ApiCall>()
    private val service =
        ApiToolService(
            contractPort =
                object : ApiContractPort {
                    override fun findAllOperations() = listOf(update, upload, secret, otp, task)
                },
            clientPort =
                object : ApiClientPort {
                    override fun execute(call: ApiCall): ApiResult {
                        calls += call
                        return ApiResult(200, null, null, ByteArray(0))
                    }
                },
        )

    @Test
    fun `only the endpoints of the API are tools, without those that open a secret`() {
        assertEquals(listOf("PutThing", "PostFile"), service.operations.map { it.name })
    }

    @Test
    fun `the parameters and the body are the arguments of a tool`() {
        val schema = service.inputSchema(update)

        assertEquals(setOf("code", "sort", "size", "body"), (schema["properties"] as Map<*, *>).keys)
        assertEquals(listOf("code", "body"), schema["required"])
    }

    @Test
    fun `the arguments become the path, the query and the body of the call`() {
        val body = mapOf("name" to "x")

        service.call(update, mapOf("code" to "abc", "sort" to listOf("from", "desc"), "size" to null, "body" to body), "TOKEN key")

        val call = calls.single()
        assertEquals(mapOf("code" to "abc"), call.pathVariables)
        assertEquals(mapOf("sort" to listOf("from", "desc")), call.queries)
        assertEquals(body, (call.payload as ApiPayload.Json).value)
        assertEquals("TOKEN key", call.authorization)
    }

    @Test
    fun `a blank path variable is refused, as it would call another endpoint`() {
        assertThrows<InvalidToolArgumentsException> { service.call(update, mapOf("code" to " ", "body" to emptyMap<String, Any>()), "") }
        assertEquals(emptyList<ApiCall>(), calls)
    }

    @Test
    fun `a file is decoded from base64`() {
        service.call(upload, mapOf("file" to mapOf("name" to "a.txt", "contentBase64" to "aGVsbG8=")), "")

        val file = calls.single().payload as ApiPayload.File
        assertEquals("a.txt", file.name)
        assertArrayEquals("hello".toByteArray(), file.content)
    }

    @Test
    fun `a file that is not base64 is refused`() {
        assertThrows<InvalidToolArgumentsException> {
            service.call(upload, mapOf("file" to mapOf("name" to "a.txt", "contentBase64" to "a")), "")
        }
    }
}
