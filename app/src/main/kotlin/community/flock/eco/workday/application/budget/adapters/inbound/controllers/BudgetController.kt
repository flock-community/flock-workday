package community.flock.eco.workday.application.budget.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.BudgetSummary
import community.flock.eco.workday.application.aggregation.authority.AggregationAuthority
import community.flock.eco.workday.application.budget.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.budget.domain.services.BudgetSummaryService
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.util.UUID

@RestController
class BudgetController(
    private val personService: PersonService,
    private val budgetSummaryService: BudgetSummaryService,
) : BudgetSummary.Handler {
    private fun authentication(): Authentication =
        SecurityContextHolder.getContext().authentication
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)

    @PreAuthorize("isAuthenticated()")
    override suspend fun budgetSummary(request: BudgetSummary.Request): BudgetSummary.Response<*> {
        val auth = authentication()
        val year = request.queries.year ?: LocalDate.now().year
        val person = resolvePerson(auth, request.queries.personId)
        return BudgetSummary.Response200(
            budgetSummaryService.getSummary(person.uuid, year).produce(),
        )
    }

    private fun resolvePerson(
        auth: Authentication,
        personId: String?,
    ): Person {
        val self = personService.findByUserCode(auth.name)
        if (personId == null) {
            return self ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "User is not linked to person")
        }
        val requested =
            try {
                UUID.fromString(personId)
            } catch (e: IllegalArgumentException) {
                throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid personId")
            }
        if (requested != self?.uuid && !auth.canQueryOthers()) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed to query other persons")
        }
        return personService.findByUuid(requested)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Person not found")
    }

    private fun Authentication.canQueryOthers(): Boolean = authorities.any { it.authority == AggregationAuthority.READ.toName() }
}
