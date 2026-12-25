package community.flock.eco.workday.application.audit.adapters.inbound.controllers

import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.application.audit.adapters.outbound.database.AuditLogRepository
import community.flock.eco.workday.application.audit.adapters.outbound.database.model.AuditLog
import community.flock.eco.workday.application.audit.authority.AuditAuthority
import community.flock.eco.workday.application.common.authority.Authority
import community.flock.eco.workday.application.person.authority.PersonAuthority
import community.flock.eco.workday.helpers.CreateHelper
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.hasSize
import org.hamcrest.Matchers.startsWith
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType.APPLICATION_JSON
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActions
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Instant
import java.util.UUID

class AuditControllerTest(
    @Autowired private val mvc: MockMvc,
    @Autowired private val auditLogRepository: AuditLogRepository,
    @Autowired private val createHelper: CreateHelper,
) : WorkdayIntegrationTest() {
    private val personUuid = UUID.randomUUID().toString()

    private fun line(
        occurredAt: String,
        itemType: String = "CLIENT",
        itemId: String = "1",
        action: String = "CREATED",
        route: String = "WEBSITE",
        actor: Pair<String, String>? = "ann" to "Ann",
        personUuid: String? = null,
        oldItem: String? = null,
        newItem: String? = """{"name":"Acme"}""",
        changes: String? = null,
    ): AuditLog =
        auditLogRepository.save(
            AuditLog(
                occurredAt = Instant.parse(occurredAt),
                actorCode = actor?.first,
                actorName = actor?.second,
                route = route,
                clientId = null,
                action = action,
                itemType = itemType,
                itemId = itemId,
                itemCode = "code-$itemId",
                personUuid = personUuid,
                oldItem = oldItem,
                newItem = newItem,
                changes = changes,
                requestId = UUID.randomUUID(),
            ),
        )

    /** The user who asks is new, and so has a line as well: of type USER, today. */
    private fun request(
        path: String,
        vararg authorities: Authority = arrayOf(AuditAuthority.READ),
    ): ResultActions =
        mvc
            .perform(
                get("/api/audit$path")
                    .with(user(CreateHelper.UserSecurity(createHelper.createUser(authorities.toSet()))))
                    .accept(APPLICATION_JSON),
            ).let {
                if (it.andReturn().request.isAsyncStarted) mvc.perform(asyncDispatch(it.andReturn())) else it
            }

    /** The ids of the lines that [query] finds, in order. */
    private fun assertFinds(
        query: String,
        vararg lines: AuditLog,
    ) {
        request("?$query")
            .andExpect(status().isOk)
            .andExpect(header().string("x-total", lines.size.toString()))
            .andExpect(jsonPath("$[*].id", contains(*lines.map { it.id.toInt() }.toTypedArray())))
    }

    @Test
    fun `only somebody with the right of the audit trail reads it`() {
        val id = line("2026-01-01T10:00:00Z").id

        listOf("", "/users", "/$id").forEach {
            request(it, PersonAuthority.ADMIN, PersonAuthority.READ).andExpect(status().isForbidden)
            request(it).andExpect(status().isOk)
        }
    }

    @Test
    fun `the newest line comes first, a page at a time`() {
        val second = line("2026-01-02T10:00:00Z")
        val first = line("2026-01-01T10:00:00Z")
        val sameMoment = line("2026-01-02T10:00:00Z")

        request("?itemType=CLIENT&page=0&size=2")
            .andExpect(status().isOk)
            .andExpect(header().string("x-total", "3"))
            .andExpect(jsonPath("$[*].id", contains(sameMoment.id.toInt(), second.id.toInt())))
        request("?itemType=CLIENT&page=1&size=2")
            .andExpect(jsonPath("$[*].id", contains(first.id.toInt())))
    }

    @Test
    fun `a page has a limit`() {
        repeat(101) { line("2026-01-01T10:00:00Z") }

        request("?size=5000").andExpect(jsonPath("$", hasSize<Any>(100)))
    }

    @Test
    fun `each filter narrows the list down`() {
        val contract =
            line("2026-01-04T10:00:00Z", itemType = "CONTRACT_INTERNAL", itemId = "item-7", personUuid = personUuid)
        val contractor = line("2026-01-03T10:00:00Z", itemType = "CONTRACTOR", action = "DELETED", route = "MCP")
        val byBob = line("2026-01-02T10:00:00Z", itemId = "item-7", actor = "bob" to "Bob", action = "UPDATED")

        assertFinds("itemType=CONTRACT", contract)
        assertFinds("itemType=CLIENT", byBob)
        assertFinds("itemId=item-7", contract, byBob)
        assertFinds("itemId=item-7&itemType=CLIENT", byBob)
        assertFinds("userCode=ann", contract, contractor)
        assertFinds("personId=$personUuid", contract)
        assertFinds("action=DELETED", contractor)
        assertFinds("route=MCP", contractor)
    }

    @Test
    fun `a day is a day in the Netherlands, and the last one is included`() {
        line("2026-01-01T22:59:59Z")
        val start = line("2026-01-01T23:00:00Z")
        val end = line("2026-01-02T22:59:59Z")
        val after = line("2026-01-02T23:00:00Z")

        assertFinds("from=2026-01-02&to=2026-01-02", end, start)
        assertFinds("from=2026-01-03&itemType=CLIENT", after)
    }

    @Test
    fun `a filter that cannot be read is refused`() {
        listOf("personId=ann", "from=yesterday", "to=31-12-2026", "action=MOVED", "route=EMAIL").forEach {
            request("?$it")
                .andExpect(status().isBadRequest)
                .andExpect(jsonPath("$.message", startsWith("${it.substringBefore("=")} must be")))
        }
    }

    @Test
    fun `a line gives the full item before and after, and what changed`() {
        val id =
            line(
                "2026-01-01T10:00:00Z",
                itemType = "ASSIGNMENT",
                action = "UPDATED",
                personUuid = personUuid,
                oldItem = """{"role":"Developer","hourlyRate":95.0,"person":{"firstname":"Ann","lastname":"Bee"}}""",
                newItem = """{"role":"Developer","hourlyRate":100.0,"person":{"firstname":"Ann","lastname":"Bee"}}""",
                changes = """[{"path":"hourlyRate","old":95.0,"new":100.0},{"path":"to","old":null,"new":"2026-12-31"}]""",
            ).id

        request("/$id")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.line.user.name").value("Ann"))
            .andExpect(jsonPath("$.line.itemName").value("Developer"))
            .andExpect(jsonPath("$.line.personName").value("Ann Bee"))
            .andExpect(jsonPath("$.line.changedFields", contains("hourlyRate", "to")))
            .andExpect(jsonPath("$.oldItem", startsWith("""{"role":"Developer","hourlyRate":95.0""")))
            .andExpect(jsonPath("$.newItem", startsWith("""{"role":"Developer","hourlyRate":100.0""")))
            .andExpect(jsonPath("$.changes[0].old").value("95.0"))
            .andExpect(jsonPath("$.changes[0].new").value("100.0"))
            .andExpect(jsonPath("$.changes[1].old").doesNotExist())
            .andExpect(jsonPath("$.changes[1].new").value("\"2026-12-31\""))
    }

    @Test
    fun `a line that is not there is not found`() {
        request("/999999999").andExpect(status().isNotFound)
    }

    @Test
    fun `everyone in the audit trail is listed once, with their latest name`() {
        line("2026-01-01T10:00:00Z", actor = "zoe" to "Zoe Old")
        line("2026-01-01T11:00:00Z", actor = "ann" to "Ann")
        line("2026-01-01T12:00:00Z", actor = "zoe" to "Aaron")
        line("2026-01-01T13:00:00Z", actor = null)

        request("/users")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[*].code", contains("zoe", "ann")))
            .andExpect(jsonPath("$[*].name", contains("Aaron", "Ann")))
    }
}
