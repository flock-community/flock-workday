package community.flock.eco.workday.application.google.adapters.inbound.controllers

import com.google.api.gax.core.CredentialsProvider
import com.google.auth.Credentials
import community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.anAssignment
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.expense.authority.ExpenseAuthority
import community.flock.eco.workday.application.google.adapters.inbound.mappers.toExport
import community.flock.eco.workday.application.google.adapters.outbound.user.GoogleUserAdapter
import community.flock.eco.workday.application.google.config.GoogleConfiguration
import community.flock.eco.workday.application.google.domain.services.WorkDayExportService
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.workday.adapters.outbound.assignment.toWorkDayAssignment
import community.flock.eco.workday.application.workday.authority.WorkDayAuthority
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.services.WorkDayService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.TestingAuthenticationToken
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.util.function.Supplier
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GoogleExportControllerTest {
    private val workDayService: WorkDayService = mockk()
    private val workDayExportService: WorkDayExportService = mockk()
    private val controller = GoogleExportController(workDayService, workDayExportService)

    private val owner =
        User(
            internalId = 1,
            code = "owner-code",
            name = "Owner",
            email = "owner@flock.community",
            enabled = true,
            authorities = setOf(),
            accounts = setOf(),
            created = null,
        )

    private fun workDay(days: List<Double>? = listOf(8.0)): WorkDay {
        val assignment = anAssignment().toDomain().toWorkDayAssignment()
        return WorkDay(
            internalId = 1,
            code = "work-day",
            from = LocalDate.of(2023, 3, 1),
            to = LocalDate.of(2023, 3, 1),
            hours = 8.0,
            days = days,
            assignment = assignment.copy(person = assignment.person.copy(userCode = owner.code)),
            status = ApprovalStatus.REQUESTED,
            sheets = listOf(),
        ).also { every { workDayService.findByCode("work-day") } returns it }
    }

    @Test
    fun `someone exports a work day of their own`() {
        val workDay = workDay()
        every { workDayExportService.export(workDay.toExport(), "owner-code") } returns "https://drive/copy"

        val response = controller.exportWorkday("work-day", TestingAuthenticationToken("owner-code", null))

        assertEquals(ExportResponse("https://drive/copy"), response)
    }

    @Test
    fun `the admin of expenses exports the work day of someone else`() {
        val workDay = workDay()
        every { workDayExportService.export(workDay.toExport(), "admin-code") } returns "https://drive/copy"

        val response =
            controller.exportWorkday(
                "work-day",
                TestingAuthenticationToken("admin-code", null, ExpenseAuthority.ADMIN.toName()),
            )

        assertEquals(ExportResponse("https://drive/copy"), response)
    }

    // Kept as it was: the admin authority of work days does not give access, the one of expenses does
    @Test
    fun `the admin of work days does not export the work day of someone else`() {
        workDay()

        val exception =
            assertThrows<ResponseStatusException> {
                controller.exportWorkday(
                    "work-day",
                    TestingAuthenticationToken("admin-code", null, WorkDayAuthority.ADMIN.toName()),
                )
            }

        assertEquals(HttpStatus.UNAUTHORIZED, exception.statusCode)
        verify(exactly = 0) { workDayExportService.export(any(), any()) }
    }

    @Test
    fun `an unknown work day is not found`() {
        every { workDayService.findByCode("unknown") } returns null

        val exception =
            assertThrows<ResponseStatusException> {
                controller.exportWorkday("unknown", TestingAuthenticationToken("owner-code", null))
            }

        assertEquals(HttpStatus.NOT_FOUND, exception.statusCode)
    }

    @Test
    fun `a work day without hours per day is not exported`() {
        workDay(days = null)

        val exception =
            assertThrows<ResponseStatusException> {
                controller.exportWorkday("work-day", TestingAuthenticationToken("owner-code", null))
            }

        assertEquals(HttpStatus.NOT_ACCEPTABLE, exception.statusCode)
    }

    // The controller is read before the configuration that creates the export service, as in the application
    private val contextRunner =
        ApplicationContextRunner()
            .withUserConfiguration(GoogleExportController::class.java, GoogleConfiguration::class.java)
            .withBean(
                CredentialsProvider::class.java,
                Supplier {
                    mockk<CredentialsProvider>().also { every { it.credentials } returns mockk<Credentials>() }
                },
            ).withBean(GoogleUserAdapter::class.java, Supplier { mockk<GoogleUserAdapter>() })
            .withBean(WorkDayService::class.java, Supplier { mockk<WorkDayService>() })
            .withPropertyValues("google.drive.sheets.workday.templateId=template")

    @Test
    fun `the controller and the export service exist when the google integration is not switched off`() {
        contextRunner.run { context ->
            assertTrue(context.getBeansOfType(GoogleExportController::class.java).isNotEmpty())
            assertTrue(context.getBeansOfType(WorkDayExportService::class.java).isNotEmpty())
        }
    }

    @Test
    fun `the controller and the export service do not exist when the google integration is switched off`() {
        contextRunner.withPropertyValues("flock.eco.workday.google.enabled=false").run { context ->
            assertFalse(context.containsBean("googleExportController"))
            assertTrue(context.getBeansOfType(GoogleExportController::class.java).isEmpty())
            assertTrue(context.getBeansOfType(WorkDayExportService::class.java).isEmpty())
        }
    }
}
