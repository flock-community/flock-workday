package community.flock.eco.workday.application.unassignedday.adapters.inbound.controllers

import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.unassignedday.authority.UnassignedDayAuthority
import community.flock.eco.workday.application.unassignedday.domain.services.UnassignedDayService
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.helpers.CreateHelper
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType.APPLICATION_JSON
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActions
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.LocalDate
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UnassignedDayControllerTest(
    @Autowired private val mvc: MockMvc,
    @Autowired private val createHelper: CreateHelper,
    @Autowired private val service: UnassignedDayService,
) : WorkdayIntegrationTest() {
    private val baseUrl = "/api/unassigned-days"
    private val monday = LocalDate.of(2024, 6, 3)

    private fun admin() = createHelper.createUser(UnassignedDayAuthority.entries.toSet())

    private fun employee() = createHelper.createUser(setOf(UnassignedDayAuthority.READ, UnassignedDayAuthority.WRITE))

    private fun perform(
        request: MockHttpServletRequestBuilder,
        user: User,
        body: String? = null,
    ) = mvc.perform(
        request
            .with(user(CreateHelper.UserSecurity(user)))
            .accept(APPLICATION_JSON)
            .apply { body?.let { contentType(APPLICATION_JSON).content(it) } },
    )

    private fun ResultActions.asyncDispatch(): ResultActions = mvc.perform(asyncDispatch(andReturn()))

    private fun body(
        personId: UUID,
        description: String = "Between two jobs",
        status: String = "REQUESTED",
    ) =
        """{"from":"2024-06-03","to":"2024-06-04","hours":12.0,"days":[8.0,4.0],"description":"$description","status":"$status","personId":"$personId"}"""

    @Test
    fun `an admin registers, changes and removes the unassigned days of someone`() {
        val admin = admin()
        val person = createHelper.createPersonEntity()

        perform(post(baseUrl), admin, body(person.uuid))
            .asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").isString)
            .andExpect(jsonPath("$.personId").value(person.uuid.toString()))
            .andExpect(jsonPath("$.from").value("2024-06-03"))
            .andExpect(jsonPath("$.to").value("2024-06-04"))
            .andExpect(jsonPath("$.hours").value(12.0))
            .andExpect(jsonPath("$.days[1]").value(4.0))
            .andExpect(jsonPath("$.description").value("Between two jobs"))

        val created = service.findAllActiveByPerson(monday, monday, person.uuid).single()

        perform(put("$baseUrl/${created.code}"), admin, body(person.uuid, "Waiting for a client"))
            .asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value(created.code))
            .andExpect(jsonPath("$.description").value("Waiting for a client"))
        assertEquals(1, service.findAllActiveByPerson(monday, monday, person.uuid).size)

        perform(delete("$baseUrl/${created.code}"), admin)
            .asyncDispatch()
            .andExpect(status().isNoContent)
        assertNull(service.findByCode(created.code))
    }

    @Test
    fun `an update of unassigned days that do not exist is not found`() {
        val person = createHelper.createPersonEntity()

        perform(put("$baseUrl/${UUID.randomUUID()}"), admin(), body(person.uuid))
            .asyncDispatch()
            .andExpect(status().isNotFound)
    }

    @Test
    fun `an admin sees the unassigned days of the person asked for`() {
        val person = createHelper.createPersonEntity()
        createHelper.createUnassignedDay(person, monday, monday.plusDays(4))
        createHelper.createUnassignedDay(createHelper.createPersonEntity(), monday, monday.plusDays(4))

        perform(get("$baseUrl?personId=${person.uuid}"), admin())
            .asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(header().string("x-total", "1"))
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].personId").value(person.uuid.toString()))
    }

    @Test
    fun `an employee only sees their own unassigned days, whoever they ask for`() {
        val employee = employee()
        val self = createHelper.createPersonEntity("john", "doe", employee.code)
        val other = createHelper.createPersonEntity()
        val own = createHelper.createUnassignedDay(self, monday, monday.plusDays(4))
        val others = createHelper.createUnassignedDay(other, monday, monday.plusDays(4))

        perform(get("$baseUrl?personId=${other.uuid}"), employee)
            .asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].code").value(own.code))
        perform(get("$baseUrl/${own.code}"), employee).asyncDispatch().andExpect(status().isOk)
        perform(get("$baseUrl/${others.code}"), employee).asyncDispatch().andExpect(status().isForbidden)
    }

    @Test
    fun `an employee registers their own unassigned days, which start as requested`() {
        val employee = employee()
        val self = createHelper.createPersonEntity("john", "doe", employee.code)
        val other = createHelper.createPersonEntity()

        // Neither the person nor the status of the form counts
        perform(post(baseUrl), employee, body(other.uuid, status = "APPROVED"))
            .asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.personId").value(self.uuid.toString()))
            .andExpect(jsonPath("$.status").value("REQUESTED"))
        val own = service.findAllActiveByPerson(monday, monday, self.uuid).single()

        perform(put("$baseUrl/${own.code}"), employee, body(other.uuid, "Waiting for a client"))
            .asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.personId").value(self.uuid.toString()))
            .andExpect(jsonPath("$.description").value("Waiting for a client"))
        perform(delete("$baseUrl/${own.code}"), employee).asyncDispatch().andExpect(status().isNoContent)
        assertNull(service.findByCode(own.code))
    }

    @Test
    fun `only an admin approves, after which the employee can no longer change or remove them`() {
        val employee = employee()
        val self = createHelper.createPersonEntity("john", "doe", employee.code)
        val url = "$baseUrl/${createHelper.createUnassignedDay(self, monday, monday.plusDays(1)).code}"

        perform(put(url), employee, body(self.uuid, status = "APPROVED")).asyncDispatch().andExpect(status().isForbidden)
        perform(put(url), admin(), body(self.uuid, status = "APPROVED"))
            .asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("APPROVED"))

        perform(put(url), employee, body(self.uuid)).asyncDispatch().andExpect(status().isForbidden)
        perform(delete(url), employee).asyncDispatch().andExpect(status().isForbidden)
        assertEquals(ApprovalStatus.APPROVED, service.findAllActiveByPerson(monday, monday, self.uuid).single().status)
    }

    @Test
    fun `an employee cannot change or remove the unassigned days of someone else`() {
        val employee = employee()
        createHelper.createPersonEntity("john", "doe", employee.code)
        val others = createHelper.createUnassignedDay(createHelper.createPersonEntity(), monday, monday.plusDays(1))

        perform(put("$baseUrl/${others.code}"), employee, body(others.person.uuid)).asyncDispatch().andExpect(status().isForbidden)
        perform(delete("$baseUrl/${others.code}"), employee).asyncDispatch().andExpect(status().isForbidden)
        assertEquals(others.person.uuid, service.findByCode(others.code)?.person?.uuid)
    }
}
