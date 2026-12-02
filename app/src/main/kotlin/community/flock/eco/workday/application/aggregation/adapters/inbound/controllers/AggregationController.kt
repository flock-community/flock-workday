package community.flock.eco.workday.application.aggregation.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.HackDayReportByYear
import community.flock.eco.workday.api.endpoint.HackdayDetailsMeYear
import community.flock.eco.workday.api.endpoint.HolidayDetailsMeYear
import community.flock.eco.workday.api.endpoint.HourAssignmentClientOverviewEmployee
import community.flock.eco.workday.api.endpoint.HourClientOverviewEmployee
import community.flock.eco.workday.api.endpoint.LeaveDayReportByYear
import community.flock.eco.workday.api.endpoint.LeaveDayReportMeByYear
import community.flock.eco.workday.api.endpoint.PersonNonProductiveHoursPerDay
import community.flock.eco.workday.api.endpoint.PersonReports
import community.flock.eco.workday.api.endpoint.RevenuePerClientByYear
import community.flock.eco.workday.api.endpoint.TotalsPerMonthByYear
import community.flock.eco.workday.api.endpoint.TotalsPerPersonByYear
import community.flock.eco.workday.application.aggregation.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.aggregation.domain.services.AggregationService
import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.person.service.PersonEntityFinder
import community.flock.eco.workday.application.person.service.PersonReportService
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeParseException
import java.util.UUID
import community.flock.eco.workday.api.model.AggregationPerson as AggregationPersonApi

interface AggregationHandler :
    RevenuePerClientByYear.Handler,
    TotalsPerPersonByYear.Handler,
    TotalsPerMonthByYear.Handler,
    LeaveDayReportByYear.Handler,
    LeaveDayReportMeByYear.Handler,
    HackDayReportByYear.Handler,
    HourClientOverviewEmployee.Handler,
    HourAssignmentClientOverviewEmployee.Handler,
    PersonNonProductiveHoursPerDay.Handler,
    PersonReports.Handler,
    HolidayDetailsMeYear.Handler,
    HackdayDetailsMeYear.Handler

@RestController
class AggregationController(
    private val personService: PersonService,
    // The person report is not in the layout of its slice yet: it still takes the person as an entity
    private val personEntityFinder: PersonEntityFinder,
    private val aggregationService: AggregationService,
    private val personReportService: PersonReportService,
) : AggregationHandler {
    private fun authentication(): Authentication = SecurityContextHolder.getContext().authentication

    @PreAuthorize("hasAuthority('AggregationAuthority.READ')")
    override suspend fun revenuePerClientByYear(request: RevenuePerClientByYear.Request): RevenuePerClientByYear.Response<*> {
        val year = request.queries.year
        val from = LocalDate.of(year, 1, 1)
        val to = LocalDate.of(year, 12, 31)
        return RevenuePerClientByYear.Response200(
            aggregationService.totalPerClient(from, to).map { it.produce() },
        )
    }

    @GetMapping("/api/aggregations/total-per-person-me")
    @PreAuthorize("isAuthenticated()")
    fun totalsPerPersonMeByYearMonth(authentication: Authentication): Map<YearMonth, AggregationPersonApi?> {
        val now = LocalDate.now()
        val person =
            personService.findByUserCode(authentication.name) ?: throw ResponseStatusException(HttpStatus.FORBIDDEN)
        return (0..12).associate {
            val month = YearMonth.from(now.minusMonths(it.toLong()))
            month to aggregationService.totalPerPerson(month.atDay(1), month.atEndOfMonth(), person).produce()
        }
    }

    @PreAuthorize("hasAuthority('AggregationAuthority.READ')")
    override suspend fun totalsPerPersonByYear(request: TotalsPerPersonByYear.Request): TotalsPerPersonByYear.Response<*> {
        val year = request.queries.year
        val month = request.queries.month
        val (from, to) =
            when (month) {
                null -> LocalDate.of(year, 1, 1) to LocalDate.of(year, 12, 31)
                else -> YearMonth.of(year, month).let { it.atDay(1) to it.atEndOfMonth() }
            }
        return TotalsPerPersonByYear.Response200(
            aggregationService.totalPerPerson(from, to).map { it.produce() },
        )
    }

    @PreAuthorize("hasAuthority('AggregationAuthority.READ')")
    override suspend fun totalsPerMonthByYear(request: TotalsPerMonthByYear.Request): TotalsPerMonthByYear.Response<*> {
        val year = request.queries.year
        val from = LocalDate.of(year, 1, 1)
        val to = LocalDate.of(year, 12, 31)
        return TotalsPerMonthByYear.Response200(
            aggregationService.totalPerMonth(from, to).map { it.produce() },
        )
    }

    @PreAuthorize("hasAuthority('AggregationAuthority.READ')")
    override suspend fun leaveDayReportByYear(request: LeaveDayReportByYear.Request): LeaveDayReportByYear.Response<*> =
        LeaveDayReportByYear.Response200(
            aggregationService.leaveDayReport(request.queries.year).map { it.produce() },
        )

    @PreAuthorize("isAuthenticated()")
    override suspend fun leaveDayReportMeByYear(request: LeaveDayReportMeByYear.Request): LeaveDayReportMeByYear.Response<*> {
        val person =
            personService.findByUserCode(authentication().name)
                ?: throw ResponseStatusException(HttpStatus.FORBIDDEN)
        return LeaveDayReportMeByYear.Response200(
            aggregationService.leaveDayReportMe(request.queries.year, person).produce(),
        )
    }

    @PreAuthorize("hasAuthority('AggregationAuthority.READ')")
    override suspend fun hackDayReportByYear(request: HackDayReportByYear.Request): HackDayReportByYear.Response<*> =
        HackDayReportByYear.Response200(
            aggregationService.hackdayReport(request.queries.year).map { it.produce() },
        )

    @PreAuthorize("hasAuthority('AggregationAuthority.READ')")
    override suspend fun hourClientOverviewEmployee(request: HourClientOverviewEmployee.Request): HourClientOverviewEmployee.Response<*> {
        val yearMonth = YearMonth.of(request.queries.year, request.queries.month)
        val from = yearMonth.atDay(1)
        val to = yearMonth.atEndOfMonth()
        return HourClientOverviewEmployee.Response200(
            aggregationService.clientPersonHourOverview(from, to).map { it.produce() },
        )
    }

    @PreAuthorize("hasAuthority('AggregationAuthority.READ')")
    override suspend fun hourAssignmentClientOverviewEmployee(
        request: HourAssignmentClientOverviewEmployee.Request,
    ): HourAssignmentClientOverviewEmployee.Response<*> {
        val from = LocalDate.parse(request.queries.from)
        val to = LocalDate.parse(request.queries.to)
        return HourAssignmentClientOverviewEmployee.Response200(
            aggregationService
                .clientPersonAssignmentHourOverview(from, to)
                .map { it.produce() },
        )
    }

    @PreAuthorize("isAuthenticated()")
    override suspend fun personNonProductiveHoursPerDay(
        request: PersonNonProductiveHoursPerDay.Request,
    ): PersonNonProductiveHoursPerDay.Response<*> {
        val personId = UUID.fromString(request.queries.personId)
        val from = LocalDate.parse(request.queries.from)
        val to = LocalDate.parse(request.queries.to)
        val body =
            personService.findByUuid(personId)?.let { person ->
                aggregationService
                    .personNonProductiveHoursPerDay(person, from, to)
                    .map { it.produce() }
            } ?: emptyList()
        return PersonNonProductiveHoursPerDay.Response200(body)
    }

    @PreAuthorize("hasAuthority('AggregationAuthority.READ')")
    override suspend fun personReports(request: PersonReports.Request): PersonReports.Response<*> {
        val from = request.queries.from?.toYearMonth()
        val to = request.queries.to?.toYearMonth()
        val reports =
            when (val personId = request.queries.personId) {
                null -> personReportService.personReport(from, to)
                else -> {
                    val uuid =
                        try {
                            UUID.fromString(personId)
                        } catch (e: IllegalArgumentException) {
                            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid person id: $personId")
                        }
                    val person = personEntityFinder.findByUuid(uuid) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
                    personReportService.personReport(from, to, person)
                }
            }
        return PersonReports.Response200(reports.map { it.produce() })
    }

    @PreAuthorize("isAuthenticated()")
    override suspend fun holidayDetailsMeYear(request: HolidayDetailsMeYear.Request): HolidayDetailsMeYear.Response<*> {
        val person =
            personService.findByUserCode(authentication().name)
                ?: throw ResponseStatusException(HttpStatus.FORBIDDEN)
        return HolidayDetailsMeYear.Response200(
            aggregationService.getHolidayDetailsMe(request.queries.year, person).produce(),
        )
    }

    @PreAuthorize("isAuthenticated()")
    override suspend fun hackdayDetailsMeYear(request: HackdayDetailsMeYear.Request): HackdayDetailsMeYear.Response<*> {
        val person =
            personService.findByUserCode(authentication().name)
                ?: throw ResponseStatusException(HttpStatus.FORBIDDEN)
        return HackdayDetailsMeYear.Response200(
            aggregationService.getHackdayDetailsMe(year = request.queries.year, person = person).produce(),
        )
    }
}

private fun String.toYearMonth(): YearMonth =
    try {
        YearMonth.parse(this)
    } catch (e: DateTimeParseException) {
        throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Expected a month as yyyy-MM, got: $this")
    }
