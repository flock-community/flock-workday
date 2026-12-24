package community.flock.eco.workday.application.unassignedhours.adapters.inbound.controllers

import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.application.unassignedhours.authority.UnassignedHoursAuthority
import community.flock.eco.workday.application.unassignedhours.domain.services.UnassignedHoursService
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
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class UnassignedHoursControllerTest(
    @Autowired private val mvc: MockMvc,
    @Autowired private val createHelper: CreateHelper,
    @Autowired private val service: UnassignedHoursService,
) : WorkdayIntegrationTest() {
    private val baseUrl = "/api/unassigned-hours"
    private val monday = LocalDate.of(2024, 6, 3)

    private fun admin() = createHelper.createUser(setOf(UnassignedHoursAuthority.READ, UnassignedHoursAuthority.ADMIN))

    private fun employee() = createHelper.createUser(setOf(UnassignedHoursAuthority.READ))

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
    ) = """{"from":"2024-06-03","to":"2024-06-04","hours":12.0,"days":[8.0,4.0],"description":"$description","personId":"$personId"}"""

    @Test
    fun `an admin registers, changes and removes the unassigned hours of someone`() {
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
    fun `an update of unassigned hours that do not exist is not found`() {
        val person = createHelper.createPersonEntity()

        perform(put("$baseUrl/${UUID.randomUUID()}"), admin(), body(person.uuid))
            .asyncDispatch()
            .andExpect(status().isNotFound)
    }

    @Test
    fun `an admin sees the unassigned hours of the person asked for`() {
        val person = createHelper.createPersonEntity()
        createHelper.createUnassignedHours(person, monday, monday.plusDays(4))
        createHelper.createUnassignedHours(createHelper.createPersonEntity(), monday, monday.plusDays(4))

        perform(get("$baseUrl?personId=${person.uuid}"), admin())
            .asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(header().string("x-total", "1"))
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].personId").value(person.uuid.toString()))
    }

    @Test
    fun `an employee only sees their own unassigned hours, whoever they ask for`() {
        val employee = employee()
        val self = createHelper.createPersonEntity("john", "doe", employee.code)
        val other = createHelper.createPersonEntity()
        val own = createHelper.createUnassignedHours(self, monday, monday.plusDays(4))
        val others = createHelper.createUnassignedHours(other, monday, monday.plusDays(4))

        perform(get("$baseUrl?personId=${other.uuid}"), employee)
            .asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].code").value(own.code))
        perform(get("$baseUrl/${own.code}"), employee).asyncDispatch().andExpect(status().isOk)
        perform(get("$baseUrl/${others.code}"), employee).asyncDispatch().andExpect(status().isForbidden)
    }

    @Test
    fun `an employee cannot register, change or remove unassigned hours, not even their own`() {
        val employee = employee()
        val self = createHelper.createPersonEntity("john", "doe", employee.code)
        val own = createHelper.createUnassignedHours(self, monday, monday.plusDays(4))

        perform(post(baseUrl), employee, body(self.uuid)).asyncDispatch().andExpect(status().isForbidden)
        perform(put("$baseUrl/${own.code}"), employee, body(self.uuid)).asyncDispatch().andExpect(status().isForbidden)
        perform(delete("$baseUrl/${own.code}"), employee).asyncDispatch().andExpect(status().isForbidden)

        assertNotNull(service.findByCode(own.code))
        assertEquals(1, service.findAllActiveByPerson(monday, monday, self.uuid).size)
    }
}
