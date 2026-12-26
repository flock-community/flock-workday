package community.flock.eco.workday.application.mcp.adapters.inbound.mcp

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import community.flock.eco.workday.api.McpDefinition
import community.flock.eco.workday.application.Application
import community.flock.eco.workday.application.audit.adapters.outbound.database.AuditLogRepository
import community.flock.eco.workday.application.common.authority.Authority
import community.flock.eco.workday.application.job.authority.JobAuthority
import community.flock.eco.workday.application.password.authority.PasswordAuthority
import community.flock.eco.workday.application.user.domain.model.UserAccountOauthForm
import community.flock.eco.workday.application.user.domain.model.UserAccountOauthProvider
import community.flock.eco.workday.application.user.domain.services.UserAccountService
import community.flock.eco.workday.application.workday.authority.WorkDayAuthority
import community.flock.eco.workday.config.AppTestConfig
import community.flock.eco.workday.helpers.CreateHelper
import community.flock.eco.workday.utils.CleanupDbService
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.security.oauth2.jwt.BadJwtException
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.test.context.ActiveProfiles
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Instant
import java.util.Base64
import java.util.UUID
import java.util.concurrent.CompletableFuture

/** The MCP server over real HTTP, as an MCP client calls it. */
@ActiveProfiles("test")
@AutoConfigureTestDatabase
@Import(McpServerTest.TestBeans::class, CreateHelper::class)
@SpringBootTest(
    classes = [Application::class, AppTestConfig::class],
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    // As in WebLoginCoexistenceTest: an issuer turns the flock-auth login on, a stub decoder keeps it offline
    properties = [
        "spring.security.oauth2.resourceserver.jwt.issuer-uri=https://issuer.test.local",
        "flock.eco.workday.mcp.public-url=https://workday.test.local",
        "spring.autoconfigure.exclude=" +
            "org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration," +
            "org.springframework.boot.autoconfigure.session.SessionAutoConfiguration",
    ],
)
class McpServerTest(
    @Autowired private val auditLogRepository: AuditLogRepository,
    @Autowired private val createHelper: CreateHelper,
    @Autowired private val userAccountService: UserAccountService,
    @Autowired private val objectMapper: ObjectMapper,
    @Autowired private val cleanupDbService: CleanupDbService,
    @Autowired @Qualifier("requestMappingHandlerMapping") private val handlerMapping: RequestMappingHandlerMapping,
    @LocalServerPort private val port: Int,
) {
    private val http = HttpClient.newHttpClient()

    @AfterEach
    fun resetDb() = cleanupDbService.cleanup()

    @Test
    fun `every endpoint of the API has a tool, but for the secrets of the password manager`() {
        val endpoints =
            handlerMapping.handlerMethods.keys
                .flatMap { info -> info.methodsCondition.methods.flatMap { method -> info.patternValues.map { "$method $it" } } }
                .filter { it.contains(" /api/") }
        val tools = McpDefinition.tools().map { "${it.method} /${it.path.joinToString("/")}" }

        val secrets = setOf("GET /api/passwords/{code}/secret", "GET /api/passwords/{code}/otp")
        assertTrue(endpoints.containsAll(secrets))
        // The export is only there when the Google integration is enabled, which it is not in a test
        assertEquals((endpoints - secrets).toSortedSet(), (tools - "POST /export/workday/{code}").toSortedSet())
        assertEquals(tools.size, McpDefinition.tools().distinctBy { it.name }.size)
    }

    @Test
    fun `without credentials the answer is a 401 that tells where to log in`() {
        val response = post(authorization = null, INITIALIZE)

        assertEquals(401, response.statusCode())
        assertEquals("Bearer resource_metadata=\"$METADATA_URL\"", response.headers().firstValue("WWW-Authenticate").get())
    }

    @Test
    fun `invalid credentials are refused with the same pointer`() {
        listOf("Bearer nope", "TOKEN nope").forEach {
            val response = post(it, INITIALIZE)

            assertEquals(401, response.statusCode())
            assertTrue(
                response
                    .headers()
                    .firstValue("WWW-Authenticate")
                    .get()
                    .contains("resource_metadata=\"$METADATA_URL\""),
            )
        }
    }

    @Test
    fun `the session of a logged-in browser does not give access`() {
        val login = logIn("mcp@flock.community")
        val cookie =
            login
                .headers()
                .firstValue("Set-Cookie")
                .get()
                .substringBefore(';')

        assertEquals(200, get("/api/users/me", "Cookie" to cookie).statusCode())
        assertEquals(401, post(authorization = null, INITIALIZE, "Cookie" to cookie).statusCode())
    }

    @Test
    fun `the metadata of the protected resource names the authorization server`() {
        listOf("/.well-known/oauth-protected-resource", "/.well-known/oauth-protected-resource/mcp").forEach { path ->
            val response = get(path)

            assertEquals(200, response.statusCode())
            val metadata = objectMapper.readTree(response.body())
            assertEquals("https://workday.test.local/mcp", metadata["resource"].asText())
            assertEquals(listOf("https://issuer.test.local"), metadata["authorization_servers"].map { it.asText() })
            assertTrue(metadata["scopes_supported"].map { it.asText() }.contains("openid"))
        }
    }

    @Test
    fun `a client initializes and lists the tools`() {
        val token = tokenWith()

        val initialized = rpc(token, "initialize", INITIALIZE_PARAMS)
        assertEquals("flock-workday", initialized["serverInfo"]["name"].asText())
        assertEquals(202, post(token, """{"jsonrpc":"2.0","method":"notifications/initialized"}""").statusCode())

        val tools = rpc(token, "tools/list", "{}")["tools"].associateBy { it["name"].asText() }
        assertEquals(McpDefinition.tools().size, tools.size)
        assertTrue(tools.getValue("GetJobAll")["annotations"]["readOnlyHint"].asBoolean())
        assertTrue(tools.getValue("DeleteJob")["annotations"]["destructiveHint"].asBoolean())
        // The types a schema refers to are written out: a client cannot look them up
        assertFalse(tools.values.any { it.toString().contains("\$ref") })
        val form = tools.getValue("PostJob")["inputSchema"]["properties"]["body"]
        assertEquals("object", form["type"].asText())
        assertEquals("string", form["properties"]["title"]["type"].asText())
    }

    @Test
    fun `a tool reads and writes through the API`() {
        val token = tokenWith(JobAuthority.READ, JobAuthority.WRITE, JobAuthority.ADMIN)

        val created = call(token, "PostJob", """{"body":{"title":"Kotlin","description":"Café & co"}}""")
        assertFalse(created["isError"].asBoolean())
        val code = objectMapper.readTree(created.text())["code"].asText()

        val found = call(token, "GetJobByCode", """{"code":"$code"}""")
        assertEquals("Café & co", objectMapper.readTree(found.text())["description"].asText())

        val all = call(token, "GetJobAll", """{"page":0,"size":10,"sort":"title,desc"}""")
        assertEquals("x-total: 1", all["content"][1]["text"].asText())

        assertFalse(call(token, "DeleteJob", """{"code":"$code"}""")["isError"].asBoolean())
        assertTrue(call(token, "GetJobByCode", """{"code":"$code"}""").text().startsWith("HTTP 404"))
    }

    @Test
    fun `a tool may do what the user may do, and no more`() {
        val result = call(tokenWith(JobAuthority.READ), "PostJob", """{"body":{"title":"Kotlin","description":"x"}}""")

        assertTrue(result["isError"].asBoolean())
        assertTrue(result.text().startsWith("HTTP 403"))
    }

    @Test
    fun `a password cannot be opened, whatever the user may do`() {
        listOf("GetPasswordSecret", "GetPasswordOtp").forEach { tool ->
            val response =
                post(
                    tokenWith(PasswordAuthority.READ, PasswordAuthority.ADMIN),
                    """{"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"$tool","arguments":{"code":"x"}}}""",
                )

            assertTrue(response.body().contains("Unknown tool"), response.body())
        }
    }

    @Test
    fun `a value stays inside its place in the path`() {
        val result = call(tokenWith(JobAuthority.READ), "GetJobByCode", """{"code":"../users/me?x="}""")

        assertTrue(result["isError"].asBoolean())
    }

    @Test
    fun `arguments that do not fit the contract are refused`() {
        val result = call(tokenWith(JobAuthority.WRITE), "PostJob", """{"title":"Kotlin"}""")

        assertTrue(result["isError"].asBoolean())
    }

    @Test
    fun `a file goes up and comes down`() {
        val token = tokenWith(WorkDayAuthority.READ, WorkDayAuthority.WRITE)
        val content = Base64.getEncoder().encodeToString("sheet".toByteArray())

        val uploaded = call(token, "PostWorkDaySheet", """{"body":{"file":"$content"}}""")
        assertFalse(uploaded["isError"].asBoolean(), uploaded.toString())
        val file = uploaded.text()

        val resource = call(token, "GetWorkDaySheet", """{"file":"$file","name":"hours.pdf"}""")["content"][0]["resource"]
        assertEquals("application/pdf", resource["mimeType"].asText())
        assertEquals(content, resource["blob"].asText())
    }

    @Test
    fun `an endpoint on a plain Spring mapping has the same authorities and answers as on the website`() {
        val logo = call(tokenWith(), "GetLogoImage", """{"id":"${UUID.randomUUID()}"}""")
        assertTrue(logo.text().startsWith("HTTP 404"), logo.toString())

        val file = """{"file":"${UUID.randomUUID()}","name":"hours.pdf"}"""
        listOf("GetWorkDaySheet" to file, "ExpenseGetFiles" to file, "PostWorkDaySheet" to UPLOAD, "ExpenseFilesCreate" to UPLOAD)
            .forEach { (tool, arguments) -> assertEquals("HTTP 403", call(tokenWith(), tool, arguments).text().trim(), tool) }

        val export = call(tokenWith(), "ExportWorkDay", """{"code":"x"}""")
        assertEquals("HTTP 404 The Google integration is switched off", export.text())
    }

    @Test
    fun `what a controller throws has the answer of the website`() {
        val unknown = call(tokenWith(WorkDayAuthority.READ), "GetWorkDayByCode", """{"code":"x"}""")
        assertEquals("HTTP 404 WorkDay not found", unknown.text())

        // The advice for a request body
        val invalid = call(tokenWith(WorkDayAuthority.WRITE), "PostWorkDay", """{"body":{"days":["x"]}}""")
        assertTrue(invalid["isError"].asBoolean())

        // What is not meant for a client stays in the log
        val broken = call(tokenWith(WorkDayAuthority.READ), "GetWorkDaySheet", """{"file":"no-uuid","name":"hours.pdf"}""")
        assertEquals("The call failed, it may or may not have been carried out", broken.text())
    }

    @Test
    fun `a token gives access as its user, who may exist from another login`() {
        val user = createHelper.createUser(emptySet())
        createAccount("sub-of-existing-user", user.email!!)

        val me = call("Bearer ${VALID_TOKEN}sub-of-existing-user", "GetUserMe", "{}")

        assertEquals(user.code, objectMapper.readTree(me.text())["id"].asText())
    }

    @Test
    fun `an API key does not give access`() {
        val key = userAccountService.generateKeyForUserCode(createHelper.createUser(emptySet()).code, "claude")!!.plainKey

        assertEquals(200, get("/api/users/me", "Authorization" to "TOKEN $key").statusCode())
        assertEquals(401, post("TOKEN $key", INITIALIZE).statusCode())
    }

    @Test
    fun `the audit trail tells by which way a change came in`() {
        val job = """{"title":"Kotlin","description":"x"}"""
        val token = tokenWith(JobAuthority.WRITE)
        val user = createHelper.createUser(setOf(JobAuthority.WRITE))
        val key = userAccountService.generateKeyForUserCode(user.code, "script")!!.plainKey

        call(token, "PostJob", """{"body":$job}""")
        assertEquals(200, postJob(job, "Authorization" to token).statusCode())
        assertEquals(200, postJob(job, "Authorization" to "TOKEN $key").statusCode())

        val lines = auditLogRepository.findAll().filter { it.itemType == "JOB" }.sortedBy { it.id }
        assertEquals(
            listOf("MCP" to CLIENT, "ACCESS_TOKEN" to CLIENT, "API_KEY" to null),
            lines.map { it.route to it.clientId },
        )
        assertEquals(1, lines.take(2).distinctBy { it.actorCode }.size)
        assertEquals(user.code, lines.last().actorCode)
    }

    @Test
    fun `every login on the website is recorded, and the first of the day of a program`() {
        val token = tokenWith(JobAuthority.READ)
        val key = userAccountService.generateKeyForUserCode(createHelper.createUser(emptySet()).code, "script")!!.plainKey

        repeat(2) {
            assertEquals(302, logIn("web@flock.community").statusCode())
            call(token, "GetJobAll", "{}")
            assertEquals(200, get("/api/users/me", "Authorization" to token).statusCode())
            assertEquals(200, get("/api/users/me", "Authorization" to "TOKEN $key").statusCode())
        }
        get("/api/users/me", "Authorization" to "TOKEN nope")

        val lines = auditLogRepository.findAll().filter { it.action == "LOGGED_IN" }.sortedBy { it.id }
        assertEquals(
            listOf("WEBSITE" to null, "MCP" to CLIENT, "ACCESS_TOKEN" to CLIENT, "API_KEY" to null, "WEBSITE" to null),
            lines.map { it.route to it.clientId },
        )
        val web = userAccountService.findUserAccountPasswordByUserEmail("web@flock.community")!!.user
        assertEquals(
            listOf("USER", web.internalId.toString(), web.code, web.code),
            lines[0].run { listOf(itemType, itemId, itemCode, actorCode) },
        )
        assertTrue(lines[0].newItem!!.contains("web@flock.community"))
    }

    @Test
    fun `requests of a program at the same time are one login`() {
        val token = tokenWith()

        (1..8)
            .map { CompletableFuture.supplyAsync { get("/api/users/me", "Authorization" to token).statusCode() } }
            .forEach { assertEquals(200, it.join()) }

        assertEquals(1, auditLogRepository.findAll().count { it.action == "LOGGED_IN" })
    }

    private fun logIn(email: String): HttpResponse<String> =
        http.send(
            HttpRequest
                .newBuilder(uri("/login"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("username=$email&password=$email"))
                .build(),
            HttpResponse.BodyHandlers.ofString(),
        )

    private fun postJob(
        job: String,
        vararg headers: Pair<String, String>,
    ): HttpResponse<String> =
        http.send(
            HttpRequest
                .newBuilder(uri("/api/jobs"))
                .header("Content-Type", "application/json")
                .apply { headers.forEach { (name, value) -> header(name, value) } }
                .POST(HttpRequest.BodyPublishers.ofString(job))
                .build(),
            HttpResponse.BodyHandlers.ofString(),
        )

    /** An access token of a user with these [authorities]. */
    private fun tokenWith(vararg authorities: Authority): String {
        val sub = UUID.randomUUID().toString()
        createAccount(sub, "$sub@flock.community", authorities.map { it.toName() }.toSet())
        return "Bearer $VALID_TOKEN$sub"
    }

    private fun createAccount(
        sub: String,
        email: String,
        authorities: Set<String> = emptySet(),
    ) = userAccountService.createUserAccountOauth(
        UserAccountOauthForm(
            email = email,
            name = "Kratos Mcp",
            authorities = authorities,
            reference = sub,
            provider = UserAccountOauthProvider.KRATOS,
        ),
    )

    private fun call(
        authorization: String,
        tool: String,
        arguments: String,
    ) = rpc(authorization, "tools/call", """{"name":"$tool","arguments":$arguments}""")

    private fun rpc(
        authorization: String,
        method: String,
        params: String,
    ): JsonNode {
        val response = post(authorization, """{"jsonrpc":"2.0","id":1,"method":"$method","params":$params}""")
        assertEquals(200, response.statusCode(), response.body())
        val message = objectMapper.readTree(response.body())
        assertNull(message["error"], response.body())
        return message["result"]
    }

    private fun JsonNode.text(): String = this["content"][0]["text"].asText()

    private fun uri(path: String) = URI.create("http://localhost:$port$path")

    private fun get(
        path: String,
        vararg headers: Pair<String, String>,
    ): HttpResponse<String> =
        http.send(
            HttpRequest.newBuilder(uri(path)).apply { headers.forEach { (name, value) -> header(name, value) } }.build(),
            HttpResponse.BodyHandlers.ofString(),
        )

    private fun post(
        authorization: String?,
        message: String,
        vararg headers: Pair<String, String>,
    ): HttpResponse<String> =
        http.send(
            HttpRequest
                .newBuilder(uri("/mcp"))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json, text/event-stream")
                .apply { authorization?.let { header("Authorization", it) } }
                .apply { headers.forEach { (name, value) -> header(name, value) } }
                .POST(HttpRequest.BodyPublishers.ofString(message))
                .build(),
            HttpResponse.BodyHandlers.ofString(),
        )

    // Not a @TestConfiguration: the component scan of the application would add it to every other test,
    // as it does with the decoder of WebLoginCoexistenceTest, which this one goes before
    class TestBeans {
        @Bean
        @Primary
        fun mcpJwtDecoder(): JwtDecoder =
            JwtDecoder { token ->
                if (!token.startsWith(VALID_TOKEN)) throw BadJwtException("stub decoder rejects '$token'")
                val now = Instant.now()
                Jwt
                    .withTokenValue(token)
                    .header("alg", "none")
                    .claim("client_id", CLIENT)
                    .subject(token.removePrefix(VALID_TOKEN))
                    .issuedAt(now)
                    .expiresAt(now.plusSeconds(300))
                    .build()
            }
    }

    companion object {
        private const val CLIENT = "ai-client"
        private const val VALID_TOKEN = "valid."
        private const val UPLOAD = """{"body":{"file":"eA=="}}"""
        private const val METADATA_URL = "https://workday.test.local/.well-known/oauth-protected-resource/mcp"
        private const val INITIALIZE_PARAMS =
            """{"protocolVersion":"2025-06-18","capabilities":{},"clientInfo":{"name":"test","version":"1"}}"""
        private const val INITIALIZE = """{"jsonrpc":"2.0","id":1,"method":"initialize","params":$INITIALIZE_PARAMS}"""
    }
}
