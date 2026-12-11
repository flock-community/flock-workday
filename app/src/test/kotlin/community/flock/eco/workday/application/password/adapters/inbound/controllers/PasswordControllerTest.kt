package community.flock.eco.workday.application.password.adapters.inbound.controllers

import com.fasterxml.jackson.databind.ObjectMapper
import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.application.password.adapters.outbound.database.PasswordAuditRepository
import community.flock.eco.workday.application.password.adapters.outbound.database.PasswordEntryRepository
import community.flock.eco.workday.application.password.authority.PasswordAuthority
import community.flock.eco.workday.application.user.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.user.adapters.outbound.database.model.User
import community.flock.eco.workday.helpers.CreateHelper
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType.APPLICATION_JSON
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActions
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PasswordControllerTest(
    @Autowired private val mvc: MockMvc,
    @Autowired private val mapper: ObjectMapper,
    @Autowired private val createHelper: CreateHelper,
    @Autowired private val passwordEntryRepository: PasswordEntryRepository,
    @Autowired private val passwordAuditRepository: PasswordAuditRepository,
) : WorkdayIntegrationTest() {
    private val baseUrl: String = "/api/passwords"

    private val writeAuthorities = setOf(PasswordAuthority.READ, PasswordAuthority.WRITE)
    private val adminAuthorities = writeAuthorities + PasswordAuthority.ADMIN

    private fun passwordJson(
        name: String? = "GitHub",
        url: String? = "https://github.com/login",
        username: String? = "bert@sesam.straat",
        password: String? = "hunter2",
        otp: String? = null,
        removeOtp: Boolean? = null,
        notes: String? = null,
        shared: Boolean? = null,
        agents: List<String>? = null,
    ): String =
        mapper.writeValueAsString(
            mapOf(
                "name" to name,
                "url" to url,
                "username" to username,
                "password" to password,
                "otp" to otp,
                "removeOtp" to removeOtp,
                "notes" to notes,
                "shared" to shared,
                "agents" to agents,
            ),
        )

    private fun call(
        request: MockHttpServletRequestBuilder,
        user: User,
        body: String? = null,
    ): ResultActions =
        mvc
            .perform(
                request
                    .with(user(CreateHelper.UserSecurity(user.toDomain())))
                    .apply { body?.let { content(it).contentType(APPLICATION_JSON) } }
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()

    /** Stores an entry as [user] and gives its code. */
    private fun create(
        user: User,
        body: String = passwordJson(),
    ): String =
        call(post(baseUrl), user, body)
            .andExpect(status().isOk)
            .andReturn()
            .response
            .contentAsString
            .let { mapper.readTree(it).get("code").asText() }

    @Test
    fun `POST stores a password and answers without its secrets`() {
        val bert = createHelper.createUserEntity(writeAuthorities)

        call(post(baseUrl), bert, passwordJson(name = " GitHub ", otp = "JBSWY3DPEHPK3PXP", notes = "recovery 1234"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").exists())
            .andExpect(jsonPath("$.name").value("GitHub"))
            .andExpect(jsonPath("$.url").value("https://github.com/login"))
            .andExpect(jsonPath("$.username").value("bert@sesam.straat"))
            .andExpect(jsonPath("$.hasOtp").value(true))
            .andExpect(jsonPath("$.shared").value(false))
            .andExpect(jsonPath("$.mine").value(true))
            .andExpect(jsonPath("$.updatedAt").exists())
            .andExpect(jsonPath("$.password").doesNotExist())
            .andExpect(jsonPath("$.otp").doesNotExist())
            .andExpect(jsonPath("$.notes").doesNotExist())
    }

    @Test
    fun `an entry keeps the agents its owner grants it`() {
        val bert = createHelper.createUserEntity(writeAuthorities)
        val code = create(bert, passwordJson(url = "https://stedin-vms.my.site.com/vms/login", agents = listOf("stedin-vms")))

        call(get("$baseUrl/$code"), bert)
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.agents[0]").value("stedin-vms"))
        call(put("$baseUrl/$code"), bert, passwordJson(url = "https://stedin-vms.my.site.com/vms/login"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.agents[0]").value("stedin-vms"))
        call(put("$baseUrl/$code"), bert, passwordJson(url = "https://stedin-vms.my.site.com/vms/login", agents = emptyList()))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.agents").isEmpty)
    }

    @Test
    fun `GET agents lists the agents a password can be granted to`() {
        val bert = createHelper.createUserEntity(writeAuthorities)

        call(get("/api/agents"), bert)
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[?(@.key == 'stedin-vms')].usesLogins").value(true))
    }

    @Test
    fun `the database only holds the secrets encrypted`() {
        val bert = createHelper.createUserEntity(writeAuthorities)
        val code = create(bert, passwordJson(otp = "JBSWY3DPEHPK3PXP", notes = "recovery 1234"))

        val stored = passwordEntryRepository.findByCode(code)!!

        assertEquals(bert.code, stored.ownerCode)
        listOf(stored.password, stored.otp!!, stored.notes!!).forEach {
            assertTrue(it.startsWith("v1:"))
            assertFalse(it.contains("hunter2") || it.contains("JBSWY3DPEHPK3PXP") || it.contains("recovery"))
        }
    }

    @Test
    fun `GET secret opens the password and the notes, uncached`() {
        val bert = createHelper.createUserEntity(writeAuthorities)
        val code = create(bert, passwordJson(notes = "recovery 1234"))

        call(get("$baseUrl/$code/secret"), bert)
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.password").value("hunter2"))
            .andExpect(jsonPath("$.notes").value("recovery 1234"))
            .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
    }

    @Test
    fun `GET otp gives the one-time password of the moment`() {
        val bert = createHelper.createUserEntity(writeAuthorities)
        val code = create(bert, passwordJson(otp = "otpauth://totp/GitHub:bert?secret=JBSWY3DPEHPK3PXP&digits=8&period=60"))

        call(get("$baseUrl/$code/otp"), bert)
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value(org.hamcrest.Matchers.matchesPattern("\\d{8}")))
            .andExpect(jsonPath("$.period").value(60))
            .andExpect(jsonPath("$.remainingSeconds").isNumber)
    }

    @Test
    fun `GET otp of a password without two-factor authentication is a 404`() {
        val bert = createHelper.createUserEntity(writeAuthorities)
        val code = create(bert)

        call(get("$baseUrl/$code/otp"), bert)
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.message").value("Password not found, or it has no one-time passwords"))
    }

    @Test
    fun `POST with a missing name or password, or a one-time password key that is none, is a 400`() {
        val bert = createHelper.createUserEntity(writeAuthorities)

        call(post(baseUrl), bert, passwordJson(name = "  "))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.message").value("name is required"))
        call(post(baseUrl), bert, passwordJson(password = ""))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.message").value("password is required"))
        // A body without a required field of the contract is turned down before it reaches the endpoint
        mvc
            .perform(
                post(baseUrl)
                    .with(user(CreateHelper.UserSecurity(bert.toDomain())))
                    .content(passwordJson(password = null))
                    .contentType(APPLICATION_JSON)
                    .accept(APPLICATION_JSON),
            ).andExpect(status().isBadRequest)
        call(post(baseUrl), bert, passwordJson(otp = "not a key!"))
            .andExpect(status().isBadRequest)
            .andExpect(
                jsonPath("$.message").value("The one-time password key must be the base32 key or the otpauth:// address the website shows"),
            )
    }

    @Test
    fun `a private password does not exist for anyone else, not even an admin`() {
        val bert = createHelper.createUserEntity(writeAuthorities)
        val admin = createHelper.createUserEntity(adminAuthorities)
        val code = create(bert, passwordJson(otp = "JBSWY3DPEHPK3PXP"))

        call(get("$baseUrl/$code"), admin).andExpect(status().isNotFound)
        call(get("$baseUrl/$code/secret"), admin).andExpect(status().isNotFound)
        call(get("$baseUrl/$code/otp"), admin).andExpect(status().isNotFound)
        call(put("$baseUrl/$code"), admin, passwordJson(password = "stolen")).andExpect(status().isNotFound)
        call(delete("$baseUrl/$code"), admin).andExpect(status().isNotFound)
        call(get(baseUrl), admin)
            .andExpect(status().isOk)
            .andExpect(header().string("x-total", "0"))
            .andExpect(jsonPath("$.length()").value(0))

        call(get("$baseUrl/$code/secret"), bert).andExpect(jsonPath("$.password").value("hunter2"))
    }

    @Test
    fun `GET lists my own and the shared passwords, and searches them`() {
        val bert = createHelper.createUserEntity(writeAuthorities)
        val ernie = createHelper.createUserEntity(writeAuthorities)
        create(bert, passwordJson(name = "GitHub"))
        create(bert, passwordJson(name = "Mailjet", url = "https://app.mailjet.com", shared = true))
        create(ernie, passwordJson(name = "Ernie's bank"))
        create(ernie, passwordJson(name = "AWS console", username = "flock-root", shared = true))

        call(get("$baseUrl?sort=name,asc"), bert)
            .andExpect(status().isOk)
            .andExpect(header().string("x-total", "3"))
            .andExpect(jsonPath("$[0].name").value("AWS console"))
            .andExpect(jsonPath("$[0].mine").value(false))
            .andExpect(jsonPath("$[0].shared").value(true))
            .andExpect(jsonPath("$[1].name").value("GitHub"))
            .andExpect(jsonPath("$[1].mine").value(true))
            .andExpect(jsonPath("$[2].name").value("Mailjet"))

        call(get("$baseUrl?search=MAILJET"), bert)
            .andExpect(header().string("x-total", "1"))
            .andExpect(jsonPath("$[0].name").value("Mailjet"))
        call(get("$baseUrl?search=flock-root"), bert)
            .andExpect(jsonPath("$[0].name").value("AWS console"))
        call(get("$baseUrl?search=bank"), bert)
            .andExpect(header().string("x-total", "0"))
        // What is typed is taken literally, not as a pattern
        call(get("$baseUrl?search=%25"), bert)
            .andExpect(header().string("x-total", "0"))
    }

    @Test
    fun `no list gives a password, only the call for one entry does`() {
        val bert = createHelper.createUserEntity(writeAuthorities)
        val code = create(bert, passwordJson(otp = "JBSWY3DPEHPK3PXP", notes = "recovery 1234"))

        listOf(baseUrl, "$baseUrl?search=git", "$baseUrl/$code", "$baseUrl/$code/audit").forEach { url ->
            val body =
                call(get(url), bert)
                    .andExpect(status().isOk)
                    .andReturn()
                    .response.contentAsString
            assertFalse(body.contains("hunter2") || body.contains("recovery 1234") || body.contains("JBSWY3DPEHPK3PXP"), url)
            assertFalse(body.contains("\"password\"") || body.contains("\"notes\"") || body.contains("v1:"), url)
        }
        // There is no way to ask the secrets of all entries, or of several at once
        call(get("$baseUrl/secret"), bert).andExpect(status().isNotFound)
        call(get("$baseUrl/$code,$code/secret"), bert).andExpect(status().isNotFound)
    }

    @Test
    fun `GET audit says who created, changed and opened a password`() {
        val bert = createHelper.createUserEntity("bert", writeAuthorities)
        val ernie = createHelper.createUserEntity("ernie", writeAuthorities)
        val code = create(bert, passwordJson(otp = "JBSWY3DPEHPK3PXP", shared = true))
        call(get("$baseUrl/$code"), ernie).andExpect(status().isOk)
        call(get("$baseUrl/$code/secret"), ernie).andExpect(status().isOk)
        call(get("$baseUrl/$code/otp"), ernie).andExpect(status().isOk)
        call(put("$baseUrl/$code"), ernie, passwordJson(password = "rotated", shared = true)).andExpect(status().isOk)

        call(get("$baseUrl/$code/audit"), bert)
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(4))
            .andExpect(jsonPath("$[0].action").value("UPDATED"))
            .andExpect(jsonPath("$[0].user").value("ernie"))
            .andExpect(jsonPath("$[0].userCode").value(ernie.code))
            .andExpect(jsonPath("$[0].at").exists())
            .andExpect(jsonPath("$[1].action").value("OTP_VIEWED"))
            .andExpect(jsonPath("$[2].action").value("VIEWED"))
            .andExpect(jsonPath("$[3].action").value("CREATED"))
            .andExpect(jsonPath("$[3].user").value("bert"))
    }

    @Test
    fun `the audit trail of a private password is not for others, and outlives the password`() {
        val bert = createHelper.createUserEntity(writeAuthorities)
        val admin = createHelper.createUserEntity(adminAuthorities)
        val code = create(bert)

        call(get("$baseUrl/$code/audit"), admin).andExpect(status().isNotFound)
        call(get("$baseUrl/$code/secret"), admin).andExpect(status().isNotFound)
        call(delete("$baseUrl/$code"), bert).andExpect(status().isNoContent)

        assertEquals(
            listOf("DELETED" to bert.code, "CREATED" to bert.code),
            passwordAuditRepository.findTop200ByEntryCodeOrderByOccurredAtDescIdDesc(code).map { it.action to it.userCode },
        )
    }

    @Test
    fun `PUT changes a password and keeps the one-time passwords unless told otherwise`() {
        val bert = createHelper.createUserEntity(writeAuthorities)
        val code = create(bert, passwordJson(otp = "JBSWY3DPEHPK3PXP"))

        call(put("$baseUrl/$code"), bert, passwordJson(name = "GitHub (work)", password = "changed"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value(code))
            .andExpect(jsonPath("$.name").value("GitHub (work)"))
            .andExpect(jsonPath("$.hasOtp").value(true))
        call(get("$baseUrl/$code/secret"), bert).andExpect(jsonPath("$.password").value("changed"))

        call(put("$baseUrl/$code"), bert, passwordJson(removeOtp = true))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.hasOtp").value(false))
        call(put("$baseUrl/unknown"), bert, passwordJson()).andExpect(status().isNotFound)
    }

    @Test
    fun `a shared password can be used and changed by others, but only its owner stops sharing it`() {
        val bert = createHelper.createUserEntity(writeAuthorities)
        val ernie = createHelper.createUserEntity(writeAuthorities)
        val code = create(bert, passwordJson(shared = true))

        call(get("$baseUrl/$code/secret"), ernie).andExpect(jsonPath("$.password").value("hunter2"))
        call(put("$baseUrl/$code"), ernie, passwordJson(password = "rotated", shared = true))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.mine").value(false))
        call(put("$baseUrl/$code"), ernie, passwordJson(shared = false))
            .andExpect(status().isForbidden)
            .andExpect(jsonPath("$.message").value("Only the owner can stop sharing a password"))
        call(get("$baseUrl/$code/secret"), bert).andExpect(jsonPath("$.password").value("rotated"))
    }

    @Test
    fun `DELETE is for the owner, or an admin when the password is shared`() {
        val bert = createHelper.createUserEntity(writeAuthorities)
        val ernie = createHelper.createUserEntity(writeAuthorities)
        val admin = createHelper.createUserEntity(adminAuthorities)
        val first = create(bert, passwordJson(shared = true))
        val second = create(bert)

        call(delete("$baseUrl/$first"), ernie)
            .andExpect(status().isForbidden)
            .andExpect(jsonPath("$.message").value("Only the owner or an admin can delete a shared password"))
        call(delete("$baseUrl/$first"), admin).andExpect(status().isNoContent)
        call(delete("$baseUrl/$second"), bert).andExpect(status().isNoContent)
        call(delete("$baseUrl/$second"), bert).andExpect(status().isNotFound)
        assertEquals(0, passwordEntryRepository.count())
    }

    @Test
    fun `READ authority may use passwords but not store, change or delete them`() {
        val bert = createHelper.createUserEntity(writeAuthorities)
        val reader = createHelper.createUserEntity(setOf(PasswordAuthority.READ))
        val code = create(bert, passwordJson(shared = true))

        call(get(baseUrl), reader).andExpect(status().isOk)
        call(get("$baseUrl/$code/secret"), reader).andExpect(status().isOk)
        call(post(baseUrl), reader, passwordJson()).andExpect(status().isForbidden)
        call(put("$baseUrl/$code"), reader, passwordJson()).andExpect(status().isForbidden)
        call(delete("$baseUrl/$code"), reader).andExpect(status().isForbidden)
    }

    @Test
    fun `without PasswordAuthority the endpoints are forbidden`() {
        val bert = createHelper.createUserEntity(writeAuthorities)
        val unauthorized = createHelper.createUserEntity(emptySet())
        val code = create(bert, passwordJson(shared = true))

        call(get(baseUrl), unauthorized).andExpect(status().isForbidden)
        call(get("$baseUrl/$code"), unauthorized).andExpect(status().isForbidden)
        call(get("$baseUrl/$code/secret"), unauthorized).andExpect(status().isForbidden)
        call(get("$baseUrl/$code/otp"), unauthorized).andExpect(status().isForbidden)
    }

    private fun ResultActions.asyncDispatch(): ResultActions = mvc.perform(MockMvcRequestBuilders.asyncDispatch(this.andReturn()))
}
