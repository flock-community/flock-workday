package community.flock.eco.workday.application.job.adapters.inbound.controllers

import com.fasterxml.jackson.databind.ObjectMapper
import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.application.assignment.domain.services.AssignmentService
import community.flock.eco.workday.application.client.domain.services.ClientService
import community.flock.eco.workday.application.cv.domain.services.CvService
import community.flock.eco.workday.application.job.authority.JobAuthority
import community.flock.eco.workday.application.user.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.helpers.CreateHelper
import java.time.LocalDate
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType.APPLICATION_JSON
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActions
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

class JobControllerTest(
    @Autowired private val mvc: MockMvc,
    @Autowired private val mapper: ObjectMapper,
    @Autowired private val createHelper: CreateHelper,
    @Autowired private val clientService: ClientService,
    @Autowired private val assignmentService: AssignmentService,
    @Autowired private val cvService: CvService,
) : WorkdayIntegrationTest() {
    private val baseUrl: String = "/api/jobs"

    private val adminAuthorities = setOf(JobAuthority.READ, JobAuthority.WRITE, JobAuthority.ADMIN)
    private val writeAuthorities = setOf(JobAuthority.READ, JobAuthority.WRITE)

    private fun jobJson(
        title: String? = "Kotlin developer",
        description: String? = "Build a backend in Kotlin",
        startDate: String? = null,
        endDate: String? = null,
        rate: Double? = null,
        clientCode: String? = null,
        reference: String? = null,
        deadline: String? = null,
        assignmentCode: String? = null,
        cvCode: String? = null,
    ): String =
        mapper.writeValueAsString(
            mapOf(
                "title" to title,
                "description" to description,
                "startDate" to startDate,
                "endDate" to endDate,
                "rate" to rate,
                "clientCode" to clientCode,
                "reference" to reference,
                "deadline" to deadline,
                "assignmentCode" to assignmentCode,
                "cvCode" to cvCode,
            ),
        )

    @Test
    fun `admin adds a job with dates and a rate via POST`() {
        val admin = createHelper.createUserEntity(adminAuthorities)

        mvc
            .perform(
                post(baseUrl)
                    .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                    .content(
                        jobJson(
                            startDate = "2027-01-01",
                            endDate = "2027-06-30",
                            rate = 97.5,
                            reference = " SRQ177963 ",
                            deadline = "2026-12-20T14:30:00+01:00",
                        ),
                    ).contentType(APPLICATION_JSON)
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(content().contentType(APPLICATION_JSON))
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.code").exists())
            .andExpect(jsonPath("$.title").value("Kotlin developer"))
            .andExpect(jsonPath("$.description").value("Build a backend in Kotlin"))
            .andExpect(jsonPath("$.startDate").value("2027-01-01"))
            .andExpect(jsonPath("$.endDate").value("2027-06-30"))
            .andExpect(jsonPath("$.rate").value(97.5))
            .andExpect(jsonPath("$.reference").value("SRQ177963"))
            .andExpect(jsonPath("$.deadline").value("2026-12-20T13:30:00Z"))
    }

    @Test
    fun `a job only needs a title and a description`() {
        val admin = createHelper.createUserEntity(adminAuthorities)

        mvc
            .perform(
                post(baseUrl)
                    .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                    .content(mapper.writeValueAsString(mapOf("title" to " Architect ", "description" to "Multi\nline")))
                    .contentType(APPLICATION_JSON)
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.title").value("Architect"))
            .andExpect(jsonPath("$.description").value("Multi\nline"))
            .andExpect(jsonPath("$.startDate").doesNotExist())
            .andExpect(jsonPath("$.endDate").doesNotExist())
            .andExpect(jsonPath("$.rate").doesNotExist())
            .andExpect(jsonPath("$.client").doesNotExist())
            .andExpect(jsonPath("$.reference").doesNotExist())
            .andExpect(jsonPath("$.deadline").doesNotExist())
    }

    @Test
    fun `a blank reference is no reference`() {
        val admin = createHelper.createUserEntity(adminAuthorities)

        mvc
            .perform(
                post(baseUrl)
                    .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                    .content(jobJson(reference = "  "))
                    .contentType(APPLICATION_JSON)
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.reference").doesNotExist())
    }

    @Test
    fun `a job is linked to a client, and PUT can move or unlink it`() {
        val admin = createHelper.createUserEntity(adminAuthorities)
        val acme = createHelper.createClient("Acme")
        val globex = createHelper.createClient("Globex")

        val code =
            mvc
                .perform(
                    post(baseUrl)
                        .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                        .content(jobJson(clientCode = acme.code))
                        .contentType(APPLICATION_JSON)
                        .accept(APPLICATION_JSON),
                ).asyncDispatch()
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.client.code").value(acme.code))
                .andExpect(jsonPath("$.client.name").value("Acme"))
                .andReturn()
                .let { mapper.readTree(it.response.contentAsString)["code"].asText() }

        mvc
            .perform(
                get("$baseUrl/$code")
                    .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.client.code").value(acme.code))

        mvc
            .perform(
                put("$baseUrl/$code")
                    .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                    .content(jobJson(clientCode = globex.code))
                    .contentType(APPLICATION_JSON)
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.client.name").value("Globex"))

        mvc
            .perform(
                put("$baseUrl/$code")
                    .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                    .content(jobJson())
                    .contentType(APPLICATION_JSON)
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.client").doesNotExist())
    }

    @Test
    fun `deleting a client leaves its jobs without a client`() {
        val admin = createHelper.createUserEntity(adminAuthorities)
        val client = createHelper.createClient("Short-lived")
        val job = createHelper.createJob(clientCode = client.code)

        clientService.delete(client.code)

        mvc
            .perform(
                get("$baseUrl/${job.code}")
                    .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.client").doesNotExist())
    }

    @Test
    fun `a job is linked to an assignment and a CV, and PUT can unlink them`() {
        val admin = createHelper.createUserEntity(adminAuthorities)
        val person = createHelper.createPersonEntity("Ann", "Lee")
        val assignment =
            createHelper.createAssignment(createHelper.createClient("Acme"), person, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 6, 30))
        val cv = createHelper.createCv(person, name = "CV Acme")

        val code =
            mvc
                .perform(
                    post(baseUrl)
                        .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                        .content(jobJson(assignmentCode = assignment.code, cvCode = cv.code))
                        .contentType(APPLICATION_JSON)
                        .accept(APPLICATION_JSON),
                ).asyncDispatch()
                .andExpect(status().isOk)
                .andReturn()
                .let { mapper.readTree(it.response.contentAsString)["code"].asText() }

        mvc
            .perform(
                get(baseUrl)
                    .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].assignment.code").value(assignment.code))
            .andExpect(jsonPath("$[0].assignment.role").value("Senior software engineer"))
            .andExpect(jsonPath("$[0].assignment.from").value("2027-01-01"))
            .andExpect(jsonPath("$[0].assignment.to").value("2027-06-30"))
            .andExpect(jsonPath("$[0].assignment.clientName").value("Acme"))
            .andExpect(jsonPath("$[0].assignment.personName").value("Ann Lee"))
            .andExpect(jsonPath("$[0].assignment.hourlyRate").doesNotExist())
            .andExpect(jsonPath("$[0].cv.code").value(cv.code))
            .andExpect(jsonPath("$[0].cv.name").value("CV Acme"))
            .andExpect(jsonPath("$[0].cv.personName").value("Ann Lee"))

        mvc
            .perform(
                put("$baseUrl/$code")
                    .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                    .content(jobJson())
                    .contentType(APPLICATION_JSON)
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.assignment").doesNotExist())
            .andExpect(jsonPath("$.cv").doesNotExist())
    }

    @Test
    fun `deleting an assignment or a CV leaves its jobs without it`() {
        val admin = createHelper.createUserEntity(adminAuthorities)
        val person = createHelper.createPersonEntity("Ann", "Lee")
        val assignment = createHelper.createAssignment(createHelper.createClient("Acme"), person, LocalDate.of(2027, 1, 1), null)
        val cv = createHelper.createCv(person)
        val job = createHelper.createJob(assignmentCode = assignment.code, cvCode = cv.code)

        assignmentService.deleteByCode(assignment.code)
        cvService.deleteByCode(cv.code)

        mvc
            .perform(
                get("$baseUrl/${job.code}")
                    .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.assignment").doesNotExist())
            .andExpect(jsonPath("$.cv").doesNotExist())
    }

    @Test
    fun `POST with invalid input is a 400`() {
        val admin = createHelper.createUserEntity(adminAuthorities)

        listOf(
            jobJson(title = "  ") to "title is required",
            jobJson(description = "") to "description is required",
            jobJson(startDate = "01-01-2027") to "startDate is invalid",
            jobJson(endDate = "2027-13-45") to "endDate is not a valid date",
            jobJson(startDate = "2027-02-01", endDate = "2027-01-31") to "endDate may not be before startDate",
            jobJson(rate = -10.0) to "rate may not be negative",
            jobJson(clientCode = "no-such-client") to "client no-such-client does not exist",
            jobJson(assignmentCode = "nope") to "assignment nope does not exist",
            jobJson(cvCode = "nope") to "cv nope does not exist",
            jobJson(reference = "x".repeat(256)) to "reference is invalid",
            jobJson(deadline = "2026-12-20") to "deadline is invalid",
            jobJson(deadline = "2026-12-20T14:30") to "deadline is invalid",
            jobJson(deadline = "2026-02-30T12:00:00Z") to "deadline is not a valid date and time",
        ).forEach { (body, message) ->
            mvc
                .perform(
                    post(baseUrl)
                        .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                        .content(body)
                        .contentType(APPLICATION_JSON)
                        .accept(APPLICATION_JSON),
                ).asyncDispatch()
                .andExpect(status().isBadRequest)
                .andExpect(jsonPath("$.message").value(message))
        }
    }

    @Test
    fun `POST without a title is a 400`() {
        val admin = createHelper.createUserEntity(adminAuthorities)

        mvc
            .perform(
                post(baseUrl)
                    .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                    .content(mapper.writeValueAsString(mapOf("description" to "No title")))
                    .contentType(APPLICATION_JSON)
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `GET lists the jobs a page at a time and GET by code finds one`() {
        val reader = createHelper.createUserEntity(setOf(JobAuthority.READ))
        createHelper.createJob(title = "B job")
        val job = createHelper.createJob(title = "A job", rate = 90.0, startDate = LocalDate.of(2027, 3, 1))

        mvc
            .perform(
                get("$baseUrl?sort=title,asc")
                    .with(user(CreateHelper.UserSecurity(reader.toDomain())))
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(header().string("x-total", "2"))
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].title").value("A job"))
            .andExpect(jsonPath("$[1].title").value("B job"))

        mvc
            .perform(
                get("$baseUrl/${job.code}")
                    .with(user(CreateHelper.UserSecurity(reader.toDomain())))
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.title").value("A job"))
            .andExpect(jsonPath("$.startDate").value("2027-03-01"))
            .andExpect(jsonPath("$.rate").value(90.0))

        mvc
            .perform(
                get("$baseUrl/does-not-exist")
                    .with(user(CreateHelper.UserSecurity(reader.toDomain())))
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isNotFound)
    }

    @Test
    fun `PUT updates a job and is a 404 for an unknown one`() {
        val writer = createHelper.createUserEntity(writeAuthorities)
        val job = createHelper.createJob(rate = 80.0)

        mvc
            .perform(
                put("$baseUrl/${job.code}")
                    .with(user(CreateHelper.UserSecurity(writer.toDomain())))
                    .content(jobJson(title = "Renamed", endDate = "2027-12-31"))
                    .contentType(APPLICATION_JSON)
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value(job.code))
            .andExpect(jsonPath("$.title").value("Renamed"))
            .andExpect(jsonPath("$.endDate").value("2027-12-31"))
            .andExpect(jsonPath("$.rate").doesNotExist())

        mvc
            .perform(
                put("$baseUrl/does-not-exist")
                    .with(user(CreateHelper.UserSecurity(writer.toDomain())))
                    .content(jobJson())
                    .contentType(APPLICATION_JSON)
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isNotFound)
    }

    @Test
    fun `only ADMIN may delete a job`() {
        val writer = createHelper.createUserEntity(writeAuthorities)
        val admin = createHelper.createUserEntity(adminAuthorities)
        val job = createHelper.createJob()

        mvc
            .perform(
                delete("$baseUrl/${job.code}")
                    .with(user(CreateHelper.UserSecurity(writer.toDomain())))
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isForbidden)

        mvc
            .perform(
                delete("$baseUrl/${job.code}")
                    .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isNoContent)

        mvc
            .perform(
                get("$baseUrl/${job.code}")
                    .with(user(CreateHelper.UserSecurity(admin.toDomain())))
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isNotFound)
    }

    @Test
    fun `READ may list but not add, and without JobAuthority everything is forbidden`() {
        val reader = createHelper.createUserEntity(setOf(JobAuthority.READ))
        val nobody = createHelper.createUserEntity(emptySet())

        mvc
            .perform(
                post(baseUrl)
                    .with(user(CreateHelper.UserSecurity(reader.toDomain())))
                    .content(jobJson())
                    .contentType(APPLICATION_JSON)
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isForbidden)

        mvc
            .perform(
                get(baseUrl)
                    .with(user(CreateHelper.UserSecurity(nobody.toDomain())))
                    .accept(APPLICATION_JSON),
            ).asyncDispatch()
            .andExpect(status().isForbidden)
    }

    /**
     * Wirespec handlers are suspend functions, so a handled request completes through an
     * async dispatch. A body that the contract rejects never reaches the handler: the
     * 400 is written synchronously and there is nothing to dispatch.
     */
    private fun ResultActions.asyncDispatch(): ResultActions {
        val result = andReturn()
        return if (result.request.isAsyncStarted) mvc.perform(MockMvcRequestBuilders.asyncDispatch(result)) else this
    }
}
