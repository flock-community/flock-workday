package community.flock.eco.workday.application.google.adapters.inbound.controllers

import community.flock.eco.workday.application.expense.authority.ExpenseAuthority
import community.flock.eco.workday.application.google.adapters.inbound.mappers.toExport
import community.flock.eco.workday.application.google.domain.model.ExportedWorkDay
import community.flock.eco.workday.application.google.domain.services.WorkDayExportService
import community.flock.eco.workday.application.workday.domain.services.WorkDayService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

data class ExportResponse(
    val link: String,
)

// The condition of GoogleConfiguration, which creates the export service. It was a condition on the
// bean itself, which only holds when the configuration is read before this controller; in this
// package the controller comes first.
@RestController()
@RequestMapping("/export")
@ConditionalOnProperty(
    prefix = "flock.eco.workday.google",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = true,
)
class GoogleExportController(
    private val workDayService: WorkDayService,
    private val workDayExportService: WorkDayExportService,
) {
    private val log: Logger = LoggerFactory.getLogger(GoogleExportController::class.java)

    @PostMapping("/workday/{code}")
    fun exportWorkday(
        @PathVariable code: String,
        authentication: Authentication,
    ): ExportResponse {
        log.info("Exporting workday $code to google drive")
        val workday: ExportedWorkDay =
            workDayService.findByCode(code)?.toExport()?.applyAuthentication(authentication)
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Workday not found with Id $code")
        if (workday.days == null) {
            throw ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Workday days are empty for Id $code")
        }
        val link = workDayExportService.export(workday, authentication.name)
        return ExportResponse(link)
    }

    // The admin authority of expenses decides who may export the work day of someone else, not the one
    // of work days. That looks like a mistake; kept as it was.
    private fun Authentication.isAdmin(): Boolean =
        this.authorities
            .map { it.authority }
            .contains(ExpenseAuthority.ADMIN.toName())

    private fun ExportedWorkDay.applyAuthentication(authentication: Authentication) =
        apply {
            if (!(authentication.isAdmin() || this.isOfUser(authentication.name))) {
                throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "User has no access to workday: $code")
            }
        }
}
